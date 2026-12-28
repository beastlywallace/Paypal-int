package com.payment.paypal;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"paypal.client-id=test-client-id",
		"paypal.client-secret=test-client-secret",
		"paypal.mode=sandbox"
})
class PaypalApplicationTests {

	@Test
	void contextLoads() {
	}

}
