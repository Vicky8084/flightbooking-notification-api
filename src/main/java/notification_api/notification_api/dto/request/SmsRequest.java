package notification_api.notification_api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class SmsRequest {

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9]{10}$|^[0-9]{12}$|^\\+[0-9]{10,15}$",
            message = "Phone number must be 10 digits, 12 digits, or international format (+1234567890)")
    private String phoneNumber;

    @NotBlank(message = "Message is required")
    private String message;
}