package me.feseis.fish.logistics.client;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.logistics.client.model.deepseek.AiOrderExtractDTO;
import me.feseis.fish.logistics.config.properties.DeepSeekProperties;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.vo.ai.AiChatMessageVO;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * DeepSeek 对话客户端。只做「消息进、JSON 出」，业务规则一律由服务层判定。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeepSeekClient {

    private final RestClient deepSeekRestClient;
    private final DeepSeekProperties props;
    private final ObjectMapper objectMapper;

    /**
     * 调 DeepSeek 抽取下单字段。未配置密钥、上游异常或返回非 JSON 都转成明确的业务错误码。
     */
    public AiOrderExtractDTO extract(String systemPrompt, List<AiChatMessageVO> messages) {
        if (!props.configured()) {
            log.warn("DEEPSEEK_API_KEY 未配置，智能下单不可用");
            throw BizException.of(ErrorCode.AI_UNAVAILABLE);
        }

        List<Map<String, String>> payload = new ArrayList<>();
        payload.add(Map.of("role", "system", "content", systemPrompt));
        for (AiChatMessageVO message : messages) {
            payload.add(Map.of("role", message.role(), "content", message.content()));
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", props.resolvedModel());
        body.put("temperature", 0);
        body.put("response_format", Map.of("type", "json_object"));
        body.put("messages", payload);

        JsonNode root;
        try {
            root = deepSeekRestClient.post()
                    .uri("/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + props.apiKey().trim())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .onStatus(status -> status.value() == 429,
                            (request, response) -> {
                                throw BizException.of(ErrorCode.AI_RATE_LIMITED);
                            })
                    .onStatus(HttpStatusCode::isError,
                            (request, response) -> {
                                log.warn("DeepSeek 返回异常 status={}", response.getStatusCode());
                                throw BizException.of(ErrorCode.AI_UNAVAILABLE);
                            })
                    .body(JsonNode.class);
        } catch (RestClientException e) {
            log.warn("DeepSeek 调用失败: {}", e.getMessage());
            throw BizException.of(ErrorCode.AI_UNAVAILABLE);
        }

        String content = extractContent(root);
        try {
            AiOrderExtractDTO result = objectMapper.readValue(content, AiOrderExtractDTO.class);
            if (result == null) {
                throw BizException.of(ErrorCode.AI_PARSE_FAILED);
            }
            return result;
        } catch (BizException e) {
            throw e;
        } catch (JacksonException e) {
            log.warn("DeepSeek 返回内容解析失败: {}", e.getMessage());
            throw BizException.of(ErrorCode.AI_PARSE_FAILED);
        }
    }

    private static String extractContent(JsonNode root) {
        JsonNode choices = root == null ? null : root.path("choices");
        if (choices == null || !choices.isArray() || choices.isEmpty()) {
            throw BizException.of(ErrorCode.AI_PARSE_FAILED);
        }
        JsonNode contentNode = choices.get(0).path("message").path("content");
        String content = contentNode.isMissingNode() || contentNode.isNull() ? null : contentNode.asText();
        if (content == null || content.isBlank()) {
            throw BizException.of(ErrorCode.AI_PARSE_FAILED);
        }
        return stripFence(content.trim());
    }

    /** 模型偶尔会用 Markdown 代码块包裹 JSON，去掉围栏后再解析。 */
    private static String stripFence(String text) {
        if (!text.startsWith("```")) {
            return text;
        }
        int firstLine = text.indexOf('\n');
        String inner = firstLine < 0 ? "" : text.substring(firstLine + 1);
        int fence = inner.lastIndexOf("```");
        if (fence >= 0) {
            inner = inner.substring(0, fence);
        }
        return inner.trim();
    }
}
