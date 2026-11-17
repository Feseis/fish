package me.feseis.fish.logistics.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 网点工作台静态页入口：转发到 static/workbench/index.html。
 */
@Controller
public class WorkbenchPageController {

    @GetMapping({"/workbench", "/workbench/"})
    public String workbench() {
        return "forward:/workbench/index.html";
    }
}
