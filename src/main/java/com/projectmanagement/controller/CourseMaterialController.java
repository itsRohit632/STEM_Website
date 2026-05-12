package com.projectmanagement.controller;

import com.projectmanagement.exception.ResourceNotFoundException;
import com.projectmanagement.model.CourseMaterial;
import com.projectmanagement.service.CourseMaterialService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/materials")
public class CourseMaterialController {

    private final CourseMaterialService courseMaterialService;

    public CourseMaterialController(CourseMaterialService courseMaterialService) {
        this.courseMaterialService = courseMaterialService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/upload")
    public ResponseEntity<?> uploadMaterial(
            @RequestParam("file") MultipartFile file,
            @RequestParam("courseName") String courseName,
            @RequestParam("title") String title) throws IOException {
        String result = courseMaterialService.uploadMaterial(courseName, title, file);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/user")
    public ResponseEntity<List<CourseMaterial>> getMaterialsByUser(
            @RequestParam String email) {
        return ResponseEntity.ok(courseMaterialService.getMaterialsForUser(email));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<?> downloadFile(@PathVariable Long id) throws FileNotFoundException {
        CourseMaterial cm = courseMaterialService.getMaterial(id);

        File file = new File(cm.getFilePath());
        if (!file.exists()) {
            throw new ResourceNotFoundException("File not found on disk for material id: " + id);
        }

        InputStreamResource resource = new InputStreamResource(new FileInputStream(file));
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"" + file.getName() + "\"")
            .contentLength(file.length())
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(resource);
    }
}
