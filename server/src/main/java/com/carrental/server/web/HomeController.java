package com.carrental.server.web;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String root(Authentication auth) {
        return (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser"))
                ? "redirect:/public/"
                : "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
