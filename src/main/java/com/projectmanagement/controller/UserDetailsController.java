package com.projectmanagement.controller;

import com.projectmanagement.dto.UserDetailsDTO;
import com.projectmanagement.exception.BadRequestException;
import com.projectmanagement.service.UserExtraDetailsService;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@RestController
@RequestMapping("/api/user-details")
public class UserDetailsController {

    private final UserExtraDetailsService userExtraDetailsService;

    public UserDetailsController(UserExtraDetailsService userExtraDetailsService) {
        this.userExtraDetailsService = userExtraDetailsService;
    }

    @PostMapping(value = "/submit", consumes = "multipart/form-data")
    public ResponseEntity<String> submit(
            @ModelAttribute UserDetailsDTO dto
    ) throws IOException {
        String result = userExtraDetailsService.saveExtraDetails(
                dto.getEmail(),
                dto.getReferredBy(),
                dto.getFirstName(),
                dto.getLastName(),
                parseDate(dto.getDob(), "dob"),
                dto.getEadType(),
                parseDate(dto.getEadStartDate(), "eadStartDate"),
                Boolean.TRUE.equals(dto.getHasPriorExperience()),
                dto.getPriorExperienceDetails(),
                dto.getProgrammingLanguage(),
                dto.getResumeFile(),
                dto.getEadFile(),
                dto.getIdProofFile()
        );
        return ResponseEntity.ok(result);
    }

    private LocalDate parseDate(String value, String fieldName) {
        if (!StringUtils.hasText(value)) {
            throw new BadRequestException(fieldName + " is required");
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException ex) {
            throw new BadRequestException(fieldName + " must use ISO date format yyyy-MM-dd");
        }
    }
}
