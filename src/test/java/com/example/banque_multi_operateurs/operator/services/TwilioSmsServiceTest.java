package com.example.banque_multi_operateurs.operator.services;

import com.example.banque_multi_operateurs.operator.application.ports.out.SmsService;
import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.TwilioSmsService;
import com.twilio.http.TwilioRestClient;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileReader;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** Sends a real SMS, so it only runs when twilio.send-real-sms=true in secrets.properties. */
class TwilioSmsServiceTest {

    @Test
    void shouldSendRealSms() throws Exception {
        File file = new File("secrets.properties");
        assumeTrue(file.exists(), "No secrets.properties");

        Properties secrets = new Properties();
        try (FileReader reader = new FileReader(file)) {
            secrets.load(reader);
        }
        assumeTrue("true".equals(secrets.getProperty("twilio.send-real-sms")), "twilio.send-real-sms is not true");

        TwilioRestClient client = new TwilioRestClient.Builder(
                secrets.getProperty("twilio.account-sid"),
                secrets.getProperty("twilio.auth-token")).build();
        SmsService smsService = new TwilioSmsService(client, secrets.getProperty("twilio.phone-number"));

        assertDoesNotThrow(() -> smsService.sendSms(
                "Bank A", secrets.getProperty("twilio.test-recipient"), "Test SMS"));
    }
}
