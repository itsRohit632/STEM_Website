
package com.projectmanagement.controller;

import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.servlet.error.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest;
import java.util.Map;

@RestController
@RequestMapping("${server.error.path:${error.path:/error}}")
public class RestErrorController implements ErrorController {

    private final ErrorAttributes errorAttributes;

    public RestErrorController(ErrorAttributes errorAttributes) {
        this.errorAttributes = errorAttributes;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> error(WebRequest webRequest) {
        // include message, path, status, etc.
        Map<String, Object> attrs = errorAttributes.getErrorAttributes(
            webRequest, ErrorAttributeOptions.of(
                ErrorAttributeOptions.Include.MESSAGE,
                ErrorAttributeOptions.Include.PATH,
                ErrorAttributeOptions.Include.STATUS
            )
        );
        int status = (int) attrs.getOrDefault("status", 500);
        return ResponseEntity
                .status(status)
                .body(attrs);
    }

    // Optional override of getErrorPath() is no longer needed in Spring Boot 2.3+
}
