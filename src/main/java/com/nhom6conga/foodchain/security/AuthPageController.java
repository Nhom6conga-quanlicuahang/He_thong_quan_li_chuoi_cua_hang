package com.nhom6conga.foodchain.security;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.web.csrf.CsrfToken;
import jakarta.servlet.http.HttpServletRequest;

@Controller
public class AuthPageController {

    @GetMapping("/login")
    public String login(HttpServletRequest request) {
        // Resolve Spring Security's deferred token before Thymeleaf starts writing
        // the response. The login form needs it for its POST request.
        CsrfToken csrfToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (csrfToken != null) {
            csrfToken.getToken();
        }
        return "auth/login";
    }
}
