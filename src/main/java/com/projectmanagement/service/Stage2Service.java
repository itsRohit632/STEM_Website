package com.projectmanagement.service;

import com.projectmanagement.dto.Stage2DTO;
import com.projectmanagement.exception.BadRequestException;
import com.projectmanagement.exception.ResourceNotFoundException;
import com.projectmanagement.model.Stage2Details;
import com.projectmanagement.model.User;
import com.projectmanagement.repo.Stage2Repository;
import com.projectmanagement.repo.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Locale;
import java.util.Optional;

@Service
public class Stage2Service {

    private final Stage2Repository stage2Repository;
    private final UserRepository userRepository;

    public Stage2Service(Stage2Repository stage2Repository, UserRepository userRepository) {
        this.stage2Repository = stage2Repository;
        this.userRepository = userRepository;
    }

    public String assignCourse(Stage2DTO dto) {
        Optional<User> userOpt = userRepository.findByEmail(dto.getEmail());
        if (userOpt.isEmpty()) {
            throw new ResourceNotFoundException("User not found with email: " + dto.getEmail());
        }
        if (!StringUtils.hasText(dto.getCourseName())) {
            throw new BadRequestException("Course name is required");
        }

        User user = userOpt.get();
        Stage2Details details = stage2Repository.findByUser(user).orElseGet(Stage2Details::new);
        details.setUser(user);
        details.setCourseName(dto.getCourseName());
        details.setTrainingStatus(parseTrainingStatus(dto.getTrainingStatus()));
        details.setStartDate(dto.getStartDate());
        details.setExpectedEndDate(dto.getExpectedEndDate());
        details.setAssignedBy(dto.getAssignedBy());

        stage2Repository.save(details);
        return "Course assigned successfully to " + dto.getEmail();
    }

    public Stage2Details getStage2DetailsByEmail(String email) {
        return stage2Repository.findByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("No course assigned to user with email: " + email));
    }

    private Stage2Details.TrainingStatus parseTrainingStatus(String status) {
        if (!StringUtils.hasText(status)) {
            throw new BadRequestException("Training status is required");
        }
        try {
            return Stage2Details.TrainingStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid training status", status);
        }
    }
}
