package notification_api.notification_api.dto.request;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

@Data
public class EmailRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String to;

    @NotBlank(message = "Subject is required")
    private String subject;

    private String templateName;

    private Map<String, Object> templateData;

    private String textContent; // for plain text emails

    @NotNull(message = "Email type is required")
    private EmailType type;

    public enum EmailType {
        WELCOME,
        BOOKING_CONFIRMATION,
        BOOKING_CANCELLATION,
        FLIGHT_DELAY,
        AIRLINE_APPROVAL,
        PASSWORD_RESET,
        OTP,
        CUSTOM
    }
}
