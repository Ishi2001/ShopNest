package com.example.ecommerce.api_gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.cloud.config.enabled=false",
		"spring.cloud.config.import-check.enabled=false",
		"spring.config.import=",
		"jwt.secretKey=test-secret-key-for-github-actions-1234567890"
})
class ApiGatewayApplicationTests {

	@Test
	void contextLoads() {
	}

}
