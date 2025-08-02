package com.codemyth.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeRedirectController {

    /**
     * Redirects the root URL ("/") to the login/register page at "/auth".
     */
    @GetMapping("/")
    public String redirectToAuthPage() {
        return "redirect:/auth";
    }
}
