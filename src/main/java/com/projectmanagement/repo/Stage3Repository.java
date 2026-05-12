package com.projectmanagement.repo;

import com.projectmanagement.model.Stage3MockTest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface Stage3Repository extends JpaRepository<Stage3MockTest, Long> {
 List<Stage3MockTest> findByUserEmail(String email);

 Optional<Stage3MockTest> findByUserEmailAndTestNameAndTestDate(
     String email, String testName, LocalDate testDate
 );
}
