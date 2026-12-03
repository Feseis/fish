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

    @GetMapping("/workbench/staff")
    public String staff() {
        return "forward:/workbench/staff.html";
    }

    @GetMapping("/workbench/vehicles")
    public String vehicles() {
        return "forward:/workbench/vehicles.html";
    }

    @GetMapping("/workbench/lines")
    public String lines() {
        return "forward:/workbench/lines.html";
    }

    @GetMapping("/workbench/pricing")
    public String pricing() {
        return "forward:/workbench/pricing.html";
    }

    @GetMapping("/workbench/insurance")
    public String insurance() {
        return "forward:/workbench/insurance.html";
    }

    @GetMapping("/workbench/dicts")
    public String dicts() {
        return "forward:/workbench/dicts.html";
    }

    @GetMapping("/workbench/waybills")
    public String waybills() {
        return "forward:/workbench/waybills.html";
    }

    @GetMapping("/workbench/claims")
    public String claims() {
        return "forward:/workbench/claims.html";
    }

    @GetMapping("/workbench/audit")
    public String audit() {
        return "forward:/workbench/audit.html";
    }
}
