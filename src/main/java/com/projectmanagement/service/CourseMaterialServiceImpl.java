package com.projectmanagement.service;

import com.projectmanagement.exception.BadRequestException;
import com.projectmanagement.exception.ResourceNotFoundException;
import com.projectmanagement.model.CourseMaterial;
import com.projectmanagement.model.Stage2Details;
import com.projectmanagement.model.User;
import com.projectmanagement.repo.CourseMaterialRepository;
import com.projectmanagement.repo.Stage2Repository;
import com.projectmanagement.repo.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CourseMaterialServiceImpl implements CourseMaterialService {

    private final CourseMaterialRepository courseMaterialRepository;
    private final Stage2Repository stage2Repository;
    private final UserRepository userRepository;

    @Value("${file.upload-dir:uploads}")
    private String uploadRoot;

    public CourseMaterialServiceImpl(CourseMaterialRepository courseMaterialRepository,
                                     Stage2Repository stage2Repository,
                                     UserRepository userRepository) {
        this.courseMaterialRepository = courseMaterialRepository;
        this.stage2Repository = stage2Repository;
        this.userRepository = userRepository;
    }

    @Override
    public String uploadMaterial(String courseName, String title, MultipartFile file)
            throws IOException {
        if (!StringUtils.hasText(courseName) || !StringUtils.hasText(title)) {
            throw new BadRequestException("courseName and title are required");
        }
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Uploaded material file is required");
        }

        Path materialsRoot = Paths.get(uploadRoot, "materials").toAbsolutePath().normalize();
        String safeCourseName = sanitizePathSegment(courseName, "course");
        Path courseDir = materialsRoot.resolve(safeCourseName).normalize();
        if (!courseDir.startsWith(materialsRoot)) {
            throw new BadRequestException("Invalid course name");
        }
        Files.createDirectories(courseDir);

        String originalName = StringUtils.cleanPath(
                file.getOriginalFilename() == null ? "material" : file.getOriginalFilename());
        String fileName = UUID.randomUUID() + "_" + sanitizePathSegment(originalName, "material");
        Path destination = courseDir.resolve(fileName).normalize();
        if (!destination.startsWith(courseDir)) {
            throw new BadRequestException("Invalid material filename");
        }
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, destination, StandardCopyOption.REPLACE_EXISTING);
        }

        CourseMaterial cm = new CourseMaterial();
        cm.setCourseName(courseName);
        cm.setTitle(title);
        cm.setFilePath(destination.toString());
        cm.setUploadTime(LocalDateTime.now());

        courseMaterialRepository.save(cm);
        return "Material uploaded successfully!";
    }

    @Override
    public List<CourseMaterial> getMaterialsForUser(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() ->
                new ResourceNotFoundException("User not found: " + email));

        Stage2Details stage2 = stage2Repository.findByUser(user)
            .orElseThrow(() ->
                new ResourceNotFoundException("No course enrollment for: " + email));

        return courseMaterialRepository.findByCourseName(stage2.getCourseName());
    }

    @Override
    public CourseMaterial getMaterial(Long id) {
        return courseMaterialRepository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("CourseMaterial not found with id: " + id));
    }

    private String sanitizePathSegment(String value, String fallback) {
        String candidate = StringUtils.hasText(value) ? StringUtils.cleanPath(value.trim()) : fallback;
        candidate = candidate.replace('\\', '/');
        int lastSlash = candidate.lastIndexOf('/');
        if (lastSlash >= 0) {
            candidate = candidate.substring(lastSlash + 1);
        }
        candidate = candidate.replaceAll("[^A-Za-z0-9 ._-]", "_").trim();
        return StringUtils.hasText(candidate) ? candidate : fallback;
    }
}
