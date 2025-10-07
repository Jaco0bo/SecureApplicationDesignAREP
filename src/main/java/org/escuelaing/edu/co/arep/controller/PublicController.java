package org.escuelaing.edu.co.arep.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PublicController {
    @GetMapping("/api/public/ping")
    public String ping() {
        return "pong";
    }
}