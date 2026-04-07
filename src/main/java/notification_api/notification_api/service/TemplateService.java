package notification_api.notification_api.service;

import lombok.RequiredArgsConstructor;
import notification_api.notification_api.exception.CustomExceptions;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class TemplateService {

    private final SpringTemplateEngine templateEngine;

    public String processTemplate(String templateName, Map<String, Object> variables) {
        try {
            Context context = new Context();
            if (variables != null) {
                variables.forEach(context::setVariable);
            }
            return templateEngine.process(templateName, context);
        } catch (Exception e) {
            throw new CustomExceptions.TemplateNotFoundException(
                    "Template not found: " + templateName + " - " + e.getMessage()
            );
        }
    }

    public String getWelcomeTemplate(String name) {
        return processTemplate("customer-welcome", Map.of("name", name));
    }

    public String getBookingConfirmationTemplate(Map<String, Object> data) {
        return processTemplate("booking-confirmation-details", data);
    }

    public String getBookingCancellationTemplate(Map<String, Object> data) {
        return processTemplate("booking-cancellation", data);
    }

    public String getFlightDelayTemplate(Map<String, Object> data) {
        return processTemplate("flight-delay", data);
    }

    public String getAirlineApprovalTemplate(Map<String, Object> data) {
        return processTemplate("airline-approval", data);
    }

    public String getPasswordResetTemplate(Map<String, Object> data) {
        return processTemplate("password-reset", data);
    }

    public String getOtpTemplate(String name, String otp, int expiryMinutes) {
        return processTemplate("otp-email", Map.of(
                "name", name,
                "otp", otp,
                "expiry", expiryMinutes
        ));
    }
}