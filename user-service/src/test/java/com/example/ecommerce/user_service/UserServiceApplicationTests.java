package com.example.ecommerce.user_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
		"spring.config.import=optional:configserver:",
		"spring.cloud.config.enabled=false",
		"spring.cloud.config.import-check.enabled=false",
		"eureka.client.enabled=false",
		"spring.datasource.url=jdbc:h2:mem:user-context-test;DB_CLOSE_DELAY=-1",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.sql.init.mode=never",
		"jwt.secretKey=test-only-secret-key-with-at-least-32-characters",
		"jwt.expiration=3600000"
})
class UserServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
