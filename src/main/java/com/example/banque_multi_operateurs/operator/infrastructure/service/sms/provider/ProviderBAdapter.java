package com.example.banque_multi_operateurs.operator.infrastructure.service.sms.provider;

import com.example.banque_multi_operateurs.operator.application.ports.out.SmsGateway;
import org.springframework.web.util.HtmlUtils;

/** Translates an SMS into the SOAP envelope of provider B. */
public class ProviderBAdapter implements SmsGateway {

    private final ProviderBApi api;

    public ProviderBAdapter(ProviderBApi api) {
        this.api = api;
    }

    @Override
    public void sendSms(String recipient, String message) {
        String envelope = """
                <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
                  <soap:Body>
                    <SendSms>
                      <Recipient>%s</Recipient>
                      <Message>%s</Message>
                    </SendSms>
                  </soap:Body>
                </soap:Envelope>
                """.formatted(escape(recipient), escape(message));

        String response = this.api.callSoap(envelope);

        if (!response.contains("<status>SENT</status>")) {
            throw new IllegalStateException("Provider B refused the SMS: " + response);
        }
    }

    /** A message with < or & must not break the XML. */
    private String escape(String text) {
        return HtmlUtils.htmlEscape(text, "UTF-8");
    }
}
