package com.example.ecommerce.api_gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.config.import=optional:configserver:")
class ApiGatewayApplicationTests {

	@Test
	void contextLoads() {
	}

}
