package notification_api.notification_api.service;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import notification_api.notification_api.dto.request.EmailRequest;
import notification_api.notification_api.dto.response.ApiResponse;
import notification_api.notification_api.exception.CustomExceptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateService templateService;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${otp.expiry-minutes}")
    private int otpExpiryMinutes;

    public ApiResponse sendEmail(EmailRequest request) {
        try {
            String content;

            if (request.getTemplateName() != null && request.getTemplateData() != null) {
                content = templateService.processTemplate(
                        request.getTemplateName(),
                        request.getTemplateData()
                );
            } else if (request.getType() == EmailRequest.EmailType.OTP) {
                content = templateService.getOtpTemplate(
                        (String) request.getTemplateData().get("name"),
                        (String) request.getTemplateData().get("otp"),
                        otpExpiryMinutes
                );
            } else {
                content = request.getTextContent();
            }

            sendMimeMessage(request.getTo(), request.getSubject(), content);

            log.info("✅ Email sent successfully to: {}", request.getTo());
            return ApiResponse.success("Email sent successfully");

        } catch (Exception e) {
            log.error("❌ Failed to send email to: {}", request.getTo(), e);
            throw new CustomExceptions.EmailSendingException(
                    "Failed to send email: " + e.getMessage()
            );
        }
    }

    public ApiResponse sendWelcomeEmail(String to, String name) {
        EmailRequest request = new EmailRequest();
        request.setTo(to);
        request.setSubject("Welcome to AirNova! 🎉");
        request.setType(EmailRequest.EmailType.WELCOME);
        request.setTemplateName("customer-welcome");
        request.setTemplateData(Map.of("name", name));
        return sendEmail(request);
    }

    public ApiResponse sendAirlineWelcomeEmail(String to, Map<String, Object> airlineData) {
        EmailRequest request = new EmailRequest();
        request.setTo(to);
        request.setSubject("AirNova - Airline Registration Received");
        request.setType(EmailRequest.EmailType.AIRLINE_APPROVAL);
        request.setTemplateName("airline-welcome");
        request.setTemplateData(airlineData);
        return sendEmail(request);
    }

    // ✅ FIXED: Main booking confirmation method
    public ApiResponse sendBookingConfirmation(String to, Map<String, Object> bookingData) {
        log.info("==========================================");
        log.info("📧 Sending booking confirmation to: {}", to);
        log.info("==========================================");

        try {
            String pnr = (String) bookingData.get("pnr");
            String flightNumber = (String) bookingData.get("flightNumber");

            if (pnr == null) {
                log.error("❌ PNR is null in bookingData!");
                log.error("📋 Booking data keys: {}", bookingData.keySet());
                throw new CustomExceptions.EmailSendingException("PNR is missing from booking data");
            }

            String subject = "✅ Booking Confirmed! PNR: " + pnr + " - AirNova";

            // Use the detailed template
            String content = templateService.processTemplate("booking-confirmation-details", bookingData);

            sendMimeMessage(to, subject, content);

            log.info("✅ Booking confirmation email sent successfully to: {}", to);
            return ApiResponse.success("Booking confirmation email sent to " + to);

        } catch (Exception e) {
            log.error("❌ Failed to send booking confirmation to: {}", to, e);
            throw new CustomExceptions.EmailSendingException(
                    "Failed to send booking confirmation: " + e.getMessage()
            );
        }
    }

    public ApiResponse sendBookingCancellation(String to, Map<String, Object> bookingData) {
        EmailRequest request = new EmailRequest();
        request.setTo(to);
        request.setSubject("Booking Cancelled - PNR: " + bookingData.get("pnr"));
        request.setType(EmailRequest.EmailType.BOOKING_CANCELLATION);
        request.setTemplateName("booking-cancellation");
        request.setTemplateData(bookingData);
        return sendEmail(request);
    }

    public ApiResponse sendFlightDelay(String to, Map<String, Object> delayData) {
        EmailRequest request = new EmailRequest();
        request.setTo(to);
        request.setSubject("Flight " + delayData.get("flightNumber") + " Delayed ⏰");
        request.setType(EmailRequest.EmailType.FLIGHT_DELAY);
        request.setTemplateName("flight-delay");
        request.setTemplateData(delayData);
        return sendEmail(request);
    }

    public ApiResponse sendAirlineApproval(String to, Map<String, Object> airlineData) {
        EmailRequest request = new EmailRequest();
        request.setTo(to);
        request.setSubject("Your Airline Has Been Approved! ✅");
        request.setType(EmailRequest.EmailType.AIRLINE_APPROVAL);
        request.setTemplateName("airline-approval");
        request.setTemplateData(airlineData);
        return sendEmail(request);
    }

    public ApiResponse sendPasswordReset(String to, Map<String, Object> resetData) {
        EmailRequest request = new EmailRequest();
        request.setTo(to);
        request.setSubject("Reset Your Password");
        request.setType(EmailRequest.EmailType.PASSWORD_RESET);
        request.setTemplateName("password-reset");
        request.setTemplateData(resetData);
        return sendEmail(request);
    }

    public ApiResponse sendOtpEmail(String to, String name, String otp) {
        EmailRequest request = new EmailRequest();
        request.setTo(to);
        request.setSubject("Your AirNova Verification Code");
        request.setType(EmailRequest.EmailType.OTP);
        request.setTemplateData(Map.of(
                "name", name,
                "otp", otp
        ));
        return sendEmail(request);
    }

    private void sendMimeMessage(String to, String subject, String htmlContent) throws jakarta.mail.MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromEmail);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlContent, true);

        mailSender.send(message);
        log.info("📨 MimeMessage sent to: {}", to);
    }

    public ApiResponse sendAirlinePendingNotification(String to, Map<String, Object> airlineData, String approveUrl, String rejectUrl) {
        EmailRequest request = new EmailRequest();
        request.setTo(to);
        request.setSubject("New Airline Registration - Action Required ⚠️");
        request.setType(EmailRequest.EmailType.AIRLINE_APPROVAL);
        request.setTemplateName("airline-pending-notification");

        Map<String, Object> templateData = new HashMap<>(airlineData);
        templateData.put("approveUrl", approveUrl);
        templateData.put("rejectUrl", rejectUrl);
        request.setTemplateData(templateData);

        return sendEmail(request);
    }

    public ApiResponse sendAirlineApprovedEmail(String to, Map<String, Object> airlineData, String dashboardUrl) {
        EmailRequest request = new EmailRequest();
        request.setTo(to);
        request.setSubject("Congratulations! Your Airline Has Been Approved 🎉");
        request.setType(EmailRequest.EmailType.AIRLINE_APPROVAL);
        request.setTemplateName("airline-approved");

        Map<String, Object> templateData = new HashMap<>(airlineData);
        templateData.put("dashboardUrl", dashboardUrl);
        request.setTemplateData(templateData);

        return sendEmail(request);
    }

    public ApiResponse sendAirlineRejectedEmail(String to, Map<String, Object> airlineData, String rejectionReason, String registerUrl) {
        EmailRequest request = new EmailRequest();
        request.setTo(to);
        request.setSubject("Update on Your Airline Registration");
        request.setType(EmailRequest.EmailType.AIRLINE_APPROVAL);
        request.setTemplateName("airline-rejected");

        Map<String, Object> templateData = new HashMap<>(airlineData);
        templateData.put("rejectionReason", rejectionReason);
        templateData.put("registerUrl", registerUrl);
        request.setTemplateData(templateData);

        return sendEmail(request);
    }
}