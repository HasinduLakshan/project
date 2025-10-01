package com.construction.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class HomeController {

    @RequestMapping("/")
    public String home() {
        return "redirect:/index.html";
    }

    @RequestMapping("/login")
    public String login() {
        return "redirect:/login.html";
    }

    @RequestMapping("/register")
    public String register() {
        return "redirect:/register.html";
    }

    @RequestMapping("/admin")
    public String admin() {
        return "redirect:/admin-login.html";
    }
}