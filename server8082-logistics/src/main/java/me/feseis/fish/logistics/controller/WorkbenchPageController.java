package me.feseis.fish.logistics.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 网点工作台页面入口：对外使用无 .html 后缀的地址，内部转发到静态页。
 */
@Controller
public class WorkbenchPageController {

    @GetMapping("/workbench")
    public String root() {
        return "redirect:/workbench/";
    }

    @GetMapping("/workbench/")
    public String overview() {
        return "forward:/workbench/index.html";
    }

    @GetMapping("/workbench/login")
    public String login() {
        return "forward:/workbench/login.html";
    }

    @GetMapping("/workbench/operation")
    public String operation() {
        return "forward:/workbench/operation.html";
    }

    @GetMapping("/workbench/handovers")
    public String handovers() {
        return "forward:/workbench/handovers.html";
    }

    @GetMapping("/workbench/tools")
    public String tools() {
        return "forward:/workbench/tools.html";
    }
}
