package com.example.banque_multi_operateurs.operator.services;

import com.example.banque_multi_operateurs.operator.application.ports.out.SmsService;
import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.SmsNotificationService;
import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.TwilioSmsService;
import com.example.banque_multi_operateurs.operator.infrastructure.spring.OperatorConfiguration;
import com.twilio.http.TwilioRestClient;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.mock;

class SmsNotificationServiceTest {

    @AfterEach
    void tearDown() {
        // The instance is shared by all the tests
        SmsNotificationService.getInstance().close();
    }

    @Test
    void shouldBeOpenOnlyWhileTheApplicationRuns() {
        new ApplicationContextRunner()
                .withUserConfiguration(OperatorConfiguration.class)
                .withBean(EntityManager.class, () -> mock(EntityManager.class))
                .withPropertyValues("sms.provider=B")
                .run(context -> {
                    assertSame(SmsNotificationService.getInstance(), context.getBean(SmsService.class));
                    assertTrue(SmsNotificationService.getInstance().isOpen());
                });

        assertFalse(SmsNotificationService.getInstance().isOpen());
    }

    /** The calling code stays the same: only the provider changes. */
    @Test
    void shouldChangeProvider() {
        List<String> firstProvider = new ArrayList<>();
        List<String> secondProvider = new ArrayList<>();
        SmsNotificationService service = SmsNotificationService.getInstance();

        service.open((recipient, message) -> firstProvider.add(recipient + ": " + message));
        service.sendSms("Bank A", "+237600000000", "Hello");
        service.open((recipient, message) -> secondProvider.add(recipient + ": " + message));
        service.sendSms("Bank A", "+237600000000", "Hello");

        assertEquals(List.of("+237600000000: Bank A: Hello"), firstProvider);
        assertEquals(List.of("+237600000000: Bank A: Hello"), secondProvider);
    }

    /** Sends a real SMS, so it only runs when twilio.send-real-sms=true in secrets.properties. */
    @Test
    void shouldSendRealSms() throws Exception {
        File file = new File("secrets.properties");
        assumeTrue(file.exists(), "No secrets.properties");

        Properties secrets = new Properties();
        try (FileReader reader = new FileReader(file)) {
            secrets.load(reader);
        }
        assumeTrue("true".equals(secrets.getProperty("twilio.send-real-sms")), "twilio.send-real-sms is not true");

        SmsNotificationService smsService = SmsNotificationService.getInstance();
        TwilioRestClient client = new TwilioRestClient.Builder(
                secrets.getProperty("twilio.account-sid"),
                secrets.getProperty("twilio.auth-token")).build();
        smsService.open(new TwilioSmsService(client, secrets.getProperty("twilio.phone-number")));

        assertDoesNotThrow(() -> smsService.sendSms(
                "Bank A", secrets.getProperty("twilio.test-recipient"), "Test SMS"));
    }
}
