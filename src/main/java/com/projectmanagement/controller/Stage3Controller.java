// src/main/java/com/projectmanagement/controller/Stage3Controller.java
package com.projectmanagement.controller;

import com.projectmanagement.dto.Stage3MockDTO;
import com.projectmanagement.model.Stage3MockTest;
import com.projectmanagement.service.Stage3Service;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stage3")
public class Stage3Controller {

    private final Stage3Service stage3Service;

    public Stage3Controller(Stage3Service stage3Service) {
        this.stage3Service = stage3Service;
    }

    /**
     * Submit a mock test record for a user.
     * POST /api/stage3/add?email=you@example.com
     */
    @PostMapping({"/add", "/submit-score"})
    public ResponseEntity<String> addMockTest(
            @RequestParam("email") String email,
            @RequestBody Stage3MockTest test
    ) {
        String result = stage3Service.addMockTest(email, test);
        return ResponseEntity.ok(result);
    }

    /**
     * Get all tests by email (query param).
     * GET /api/stage3/tests?email=you@example.com
     */
    @GetMapping("/tests")
    public ResponseEntity<List<Stage3MockTest>> getTestsByParam(
            @RequestParam("email") String email
    ) {
        return ResponseEntity.ok(stage3Service.getMockTests(email));
    }

    /**
     * Get all tests by email (path variable).
     * GET /api/stage3/tests/{email}
     */
    @GetMapping("/tests/{email}")
    public ResponseEntity<List<Stage3MockTest>> getTestsByPath(
            @PathVariable("email") String email
    ) {
        return ResponseEntity.ok(stage3Service.getMockTests(email));
    }

    /**
     * Get summary by email (query param).
     * GET /api/stage3/summary?email=you@example.com
     */
    @GetMapping("/summary")
    public ResponseEntity<Stage3MockDTO> getSummaryByParam(
            @RequestParam("email") String email
    ) {
        return ResponseEntity.ok(stage3Service.getMockSummary(email));
    }

    /**
     * Get summary by email (path variable).
     * GET /api/stage3/summary/{email}
     */
    @GetMapping("/summary/{email}")
    public ResponseEntity<Stage3MockDTO> getSummaryByPath(
            @PathVariable("email") String email
    ) {
        return ResponseEntity.ok(stage3Service.getMockSummary(email));
    }
}
