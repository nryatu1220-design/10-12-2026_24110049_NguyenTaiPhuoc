package vn.iotstar.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {
    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/admin/category")
    public String category() {
        return "admin/category";
    }

    @GetMapping("/admin/product")
    public String product() {
        return "admin/product";
    }
}
