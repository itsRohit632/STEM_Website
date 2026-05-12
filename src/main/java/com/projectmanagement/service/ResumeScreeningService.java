package com.projectmanagement.service;

import com.projectmanagement.dto.ResumeScreeningDTO;
import com.projectmanagement.exception.BadRequestException;
import com.projectmanagement.exception.ResourceNotFoundException;
import com.projectmanagement.model.ResumeScreening;
import com.projectmanagement.model.User;
import com.projectmanagement.repo.ResumeScreeningRepository;
import com.projectmanagement.repo.UserRepository;
import com.projectmanagement.utility.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ResumeScreeningService {

    private static final Logger logger = LoggerFactory.getLogger(ResumeScreeningService.class);

    private final ResumeScreeningRepository repository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public ResumeScreeningService(ResumeScreeningRepository repository, UserRepository userRepository, EmailService emailService) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    public String submitScreening(ResumeScreeningDTO dto) {
        Optional<User> userOpt = userRepository.findByEmail(dto.getEmail());
        if (userOpt.isEmpty()) {
            throw new ResourceNotFoundException("User not found with email: " + dto.getEmail());
        }

        User user = userOpt.get();

        if (repository.findByUser(user).isPresent()) {
            throw new BadRequestException("Resume screening already exists for this user");
        }

        int communication = requireScore(dto.getCommunication(), "communication");
        int fluency = requireScore(dto.getFluency(), "fluency");
        int technicalKnowledge = requireScore(dto.getTechnicalKnowledge(), "technicalKnowledge");
        int confidence = requireScore(dto.getConfidence(), "confidence");

        ResumeScreening screening = new ResumeScreening();
        screening.setUser(user);
        screening.setTechnology(dto.getTechnology());
        screening.setScreenedBy(dto.getScreenedBy());
        screening.setFeedback(dto.getFeedback());

        screening.setCommunication(communication);
        screening.setFluency(fluency);
        screening.setTechnicalKnowledge(technicalKnowledge);
        screening.setConfidence(confidence);

        int total = communication + fluency + technicalKnowledge + confidence;
        double avg = total / 4.0;

        boolean passed = avg >= 6.0;
        
        //*****************************//
        screening.setPassed(passed);
      //*****************************//

        repository.save(screening);

        String result = passed ? "PASSED" : "FAILED";

        // Email is optional for now
        try {
            emailService.sendEmail(
                    user.getEmail(),
                    "Resume Screening Result",
                    "Hi " + user.getFullName() + ",\n\nYour resume screening is complete.\nResult: " + result + "\nAverage Score: " + avg + "\nFeedback: " + dto.getFeedback()
            );
        } catch (RuntimeException ex) {
            logger.warn("Resume screening saved but result email could not be sent to {}", user.getEmail(), ex);
        }

        return "Resume screening submitted successfully.";
    }

    public ResumeScreening getResult(String email) {
        return userRepository.findByEmail(email)
                .flatMap(repository::findByUser)
                .orElse(null);
    }

    private int requireScore(Integer score, String fieldName) {
        if (score == null || score < 0 || score > 10) {
            throw new BadRequestException(fieldName + " score must be between 0 and 10");
        }
        return score;
    }
}
