package com.tech.fiap.notificacao;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.mail.username=test@example.invalid",
		"spring.mail.password=test-password"
})
class NotificacaoApplicationTests {

	@Test
	void contextLoads() {
	}

}
