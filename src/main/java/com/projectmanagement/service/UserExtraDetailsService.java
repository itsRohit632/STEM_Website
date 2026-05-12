package com.projectmanagement.service;

import com.projectmanagement.exception.BadRequestException;
import com.projectmanagement.exception.ResourceNotFoundException;
import com.projectmanagement.model.User;
import com.projectmanagement.model.UserDetails;
import com.projectmanagement.repo.UserDetailsRepository;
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
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserExtraDetailsService {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    private final UserDetailsRepository userDetailsRepository;
    private final UserRepository userRepository;

    public UserExtraDetailsService(UserDetailsRepository userDetailsRepository,
                                   UserRepository userRepository) {
        this.userDetailsRepository = userDetailsRepository;
        this.userRepository = userRepository;
    }

    public String saveExtraDetails(
            String email,
            String referredBy,
            String firstName,
            String lastName,
            LocalDate dob,
            String eadType,
            LocalDate eadStartDate,
            Boolean hasPriorExperience,
            String priorExperienceDetails,
            String programmingLanguage,
            MultipartFile resumeFile,
            MultipartFile eadFile,
            MultipartFile idProofFile
    ) throws IOException {

        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            throw new ResourceNotFoundException("User with email '" + email + "' not found");
        }

        // Ensure upload directory exists
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        // Save files and capture filenames
        String resumeFileName = saveFile(resumeFile, uploadPath);
        String eadFileName    = saveFile(eadFile, uploadPath);
        String idFileName     = saveFile(idProofFile, uploadPath);

        // Build and persist UserDetails
        UserDetails details = UserDetails.builder()
                .user(userOpt.get())
                .email(email)
                .referredBy(referredBy)
                .firstName(firstName)
                .lastName(lastName)
                .dob(dob)
                .eadType(eadType)
                .eadStartDate(eadStartDate)
                .hasPriorExperience(hasPriorExperience)
                .priorExperienceDetails(priorExperienceDetails)
                .programmingLanguage(programmingLanguage)
                .resumeFileName(resumeFileName)
                .eadFileName(eadFileName)
                .idProofFileName(idFileName)
                .build();

        userDetailsRepository.save(details);
        return "User extra details saved successfully! One of our team members will reach out to you.";
    }

    /**
     * Save a single MultipartFile to disk, returning its stored filename.
     * @param file the uploaded file
     * @param uploadPath the path to the uploads directory
     * @return the generated filename, or null if no file was provided
     * @throws IOException if write fails
     */
    private String saveFile(MultipartFile file, Path uploadPath) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String originalName = StringUtils.cleanPath(
                file.getOriginalFilename() == null ? "upload" : file.getOriginalFilename());
        String filename = UUID.randomUUID() + "_" + sanitizeFileName(originalName);
        Path target = uploadPath.resolve(filename).normalize();
        if (!target.startsWith(uploadPath)) {
            throw new BadRequestException("Invalid uploaded filename");
        }
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
        }
        return filename;
    }

    private String sanitizeFileName(String value) {
        String candidate = StringUtils.hasText(value) ? value.replace('\\', '/') : "upload";
        int lastSlash = candidate.lastIndexOf('/');
        if (lastSlash >= 0) {
            candidate = candidate.substring(lastSlash + 1);
        }
        candidate = candidate.replaceAll("[^A-Za-z0-9 ._-]", "_").trim();
        return StringUtils.hasText(candidate) ? candidate : "upload";
    }
}
