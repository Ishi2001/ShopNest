package com.example.ecommerce.api_gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.cloud.config.enabled=false",
		"spring.config.import="
})
class ApiGatewayApplicationTests {

	@Test
	void contextLoads() {
	}

}
