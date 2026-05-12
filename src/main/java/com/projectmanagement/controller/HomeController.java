// src/main/java/com/projectmanagement/controller/HomeController.java
package com.projectmanagement.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class HomeController {

    /**
     * A simple secured landing endpoint.
     * Now GET / will be handled (and require a valid JWT).
     */
    @GetMapping("/")
    public ResponseEntity<String> home() {
        return ResponseEntity.ok("Welcome to the API!");
    }
}
