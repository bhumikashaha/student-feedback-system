package com.institute.feedback.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String landingPage() {
        return "index";
    }

    @GetMapping("/principal/login")
    public String principalLogin() {
        return "auth/principal-login";
    }

    @GetMapping("/hod/login")
    public String hodLogin() {
        return "auth/hod-login";
    }

    @GetMapping("/student/login")
    public String studentLogin() {
        return "auth/student-login";
    }

    @GetMapping("/403")
    public String accessDenied() {
        return "error/403";
    }
}
