package com.projectmanagement;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.profiles.active=test",
		"spring.datasource.url=jdbc:h2:mem:email_management_test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.flyway.enabled=false",
		"jwt.secret=JT04L1fyesPSPzQ10N1GH/WlsQ4fSDT2yy/5WDCYtXM=",
		"jwt.expiration=86400000",
		"spring.mail.host=localhost",
		"spring.mail.port=1025",
		"debug=false",
		"spring.main.log-startup-info=false",
		"logging.level.root=WARN",
		"logging.level.org.springframework=WARN",
		"logging.level.org.hibernate=WARN"
})
class EmailManagementNewApplicationTests {

	@Test
	void contextLoads() {
	}

}
