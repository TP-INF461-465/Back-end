package com.example.banque_multi_operateurs;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(PostgreSQLTestConfiguration.class)
@SpringBootTest(properties = "twilio.account-sid=")
class BanqueMultiOperateursApplicationTests {

	@Test
	void contextLoads() {
	}

}
