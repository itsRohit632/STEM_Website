package com.projectmanagement.service;

import com.projectmanagement.dto.Stage3MockDTO;
import com.projectmanagement.exception.BadRequestException;
import com.projectmanagement.exception.ResourceNotFoundException;
import com.projectmanagement.model.Stage3MockTest;
import com.projectmanagement.model.User;
import com.projectmanagement.repo.Stage3Repository;
import com.projectmanagement.repo.UserRepository;
import com.projectmanagement.utility.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class Stage3Service {

    private final Stage3Repository repository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Value("${admin.email:admin@example.com}")
    private String adminEmail;

    @Autowired
    public Stage3Service(Stage3Repository repository,
                         UserRepository userRepository,
                         EmailService emailService) {
        this.repository     = repository;
        this.userRepository = userRepository;
        this.emailService   = emailService;
    }

    /**
     * Adds a mock test for a given user email.
     * If testDate is null, defaults to today.
     * If a record already exists with same testName & testDate, returns a duplicate message.
     */
    @Transactional
    public String addMockTest(String email, Stage3MockTest test) {
        if (test == null) {
            throw new BadRequestException("Mock test payload is required");
        }
        if (!StringUtils.hasText(test.getTestName())) {
            throw new BadRequestException("Test name is required");
        }
        if (test.getScore() == null || test.getScore() < 0) {
            throw new BadRequestException("Score must be zero or greater");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("No user found for email: " + email));

        LocalDate date = (test.getTestDate() != null)
                ? test.getTestDate()
                : LocalDate.now();
        test.setTestDate(date);

        // Check duplicate
        Optional<Stage3MockTest> existing = repository
                .findByUserEmailAndTestNameAndTestDate(email, test.getTestName(), date);
        if (existing.isPresent()) {
            return String.format("Marks already entered for '%s' on %s",
                    test.getTestName(), date);
        }

        test.setUser(user);
        repository.save(test);

        return "Mock test added successfully for " + email + "!";
    }

    @Transactional(readOnly = true)
    public List<Stage3MockTest> getMockTests(String email) {
        return repository.findByUserEmail(email);
    }

    @Transactional(readOnly = true)
    public Stage3MockDTO getMockSummary(String email) {
        List<Stage3MockTest> tests = getMockTests(email);
        double average = tests.stream()
                              .map(Stage3MockTest::getScore)
                              .filter(Objects::nonNull)
                              .mapToInt(Integer::intValue)
                              .average()
                              .orElse(0.0);
        return new Stage3MockDTO(tests, average);
    }

    @Scheduled(cron = "0 0 8 * * MON")
    public void remindAdminWeekly() {
        String subject = "Weekly Mock Test Reminder";
        String body    = "Please add this week's mock tests for all users.";
        emailService.sendEmail(adminEmail, subject, body);
    }
}
