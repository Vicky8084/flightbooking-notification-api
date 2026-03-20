package notification_api.notification_api.config;

import com.twilio.Twilio;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class TwilioConfig {

    @Value("${twilio.account.sid}")
    private String accountSid;

    @Value("${twilio.auth.token}")
    private String authToken;

    @Value("${twilio.phone.number}")
    private String twilioPhoneNumber;

    @Value("${sms.mode:demo}")
    private String smsMode;

    @PostConstruct
    public void initTwilio() {
        if ("production".equalsIgnoreCase(smsMode)) {
            Twilio.init(accountSid, authToken);
            log.info("✅ Twilio initialized in PRODUCTION mode");
            log.info("   Phone Number: {}", twilioPhoneNumber);
        } else {
            log.info("📱 Twilio running in DEMO mode (SMS will be logged only)");
            log.info("   To enable actual SMS, set sms.mode=production in application.properties");
        }
    }

    public String getTwilioPhoneNumber() {
        return twilioPhoneNumber;
    }

    public boolean isProductionMode() {
        return "production".equalsIgnoreCase(smsMode);
    }
}