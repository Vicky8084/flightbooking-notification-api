package notification_api.notification_api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import notification_api.notification_api.dto.request.EmailRequest;
import notification_api.notification_api.dto.response.ApiResponse;
import notification_api.notification_api.service.EmailService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notify/email")
@RequiredArgsConstructor
@Slf4j
public class EmailController {

    private final EmailService emailService;

    @PostMapping("/send")
    public ResponseEntity<ApiResponse> sendEmail(@Valid @RequestBody EmailRequest request) {
        return ResponseEntity.ok(emailService.sendEmail(request));
    }

    @PostMapping("/welcome")
    public ResponseEntity<ApiResponse> sendWelcomeEmail(
            @RequestParam String to,
            @RequestParam String name) {
        return ResponseEntity.ok(emailService.sendWelcomeEmail(to, name));
    }

    @PostMapping("/booking-confirmation")
    public ResponseEntity<ApiResponse> sendBookingConfirmation(
            @RequestParam String to,
            @RequestBody Map<String, Object> bookingData) {
        log.info("📧 Booking confirmation request received for: {}", to);
        log.info("📧 Booking data: {}", bookingData);
        return ResponseEntity.ok(emailService.sendBookingConfirmation(to, bookingData));
    }

    @PostMapping("/booking-cancellation")
    public ResponseEntity<ApiResponse> sendBookingCancellation(
            @RequestParam String to,
            @RequestBody Map<String, Object> bookingData) {
        return ResponseEntity.ok(emailService.sendBookingCancellation(to, bookingData));
    }

    @PostMapping("/flight-delay")
    public ResponseEntity<ApiResponse> sendFlightDelay(
            @RequestParam String to,
            @RequestBody Map<String, Object> delayData) {
        return ResponseEntity.ok(emailService.sendFlightDelay(to, delayData));
    }

    @PostMapping("/airline-approval")
    public ResponseEntity<ApiResponse> sendAirlineApproval(
            @RequestParam String to,
            @RequestBody Map<String, Object> airlineData) {
        return ResponseEntity.ok(emailService.sendAirlineApproval(to, airlineData));
    }

    @PostMapping("/password-reset")
    public ResponseEntity<ApiResponse> sendPasswordReset(
            @RequestParam String to,
            @RequestBody Map<String, Object> resetData) {
        return ResponseEntity.ok(emailService.sendPasswordReset(to, resetData));
    }

    @PostMapping("/airline-welcome")
    public ResponseEntity<ApiResponse> sendAirlineWelcomeEmail(
            @RequestParam String to,
            @RequestBody Map<String, Object> airlineData) {
        return ResponseEntity.ok(emailService.sendAirlineWelcomeEmail(to, airlineData));
    }

    @PostMapping("/airline-pending")
    public ResponseEntity<ApiResponse> sendAirlinePendingNotification(
            @RequestParam String to,
            @RequestBody Map<String, Object> airlineData) {
        String approveUrl = (String) airlineData.get("approveUrl");
        String rejectUrl = (String) airlineData.get("rejectUrl");
        return ResponseEntity.ok(emailService.sendAirlinePendingNotification(to, airlineData, approveUrl, rejectUrl));
    }

    @PostMapping("/airline-approved")
    public ResponseEntity<ApiResponse> sendAirlineApproved(
            @RequestParam String to,
            @RequestBody Map<String, Object> airlineData) {
        String dashboardUrl = (String) airlineData.get("dashboardUrl");
        return ResponseEntity.ok(emailService.sendAirlineApprovedEmail(to, airlineData, dashboardUrl));
    }

    @PostMapping("/airline-rejected")
    public ResponseEntity<ApiResponse> sendAirlineRejected(
            @RequestParam String to,
            @RequestBody Map<String, Object> airlineData) {
        String rejectionReason = (String) airlineData.get("rejectionReason");
        String registerUrl = (String) airlineData.get("registerUrl");
        return ResponseEntity.ok(emailService.sendAirlineRejectedEmail(to, airlineData, rejectionReason, registerUrl));
    }

    @PostMapping("/booking-confirmation-multiple")
    public ResponseEntity<Map<String, Object>> sendBookingConfirmationToMultiple(
            @RequestBody Map<String, Object> request) {

        Map<String, Object> response = new HashMap<>();

        try {
            List<String> passengerEmails = (List<String>) request.get("passengerEmails");
            Map<String, Object> bookingData = (Map<String, Object>) request.get("bookingData");

            int successCount = 0;
            int failCount = 0;

            for (String email : passengerEmails) {
                try {
                    emailService.sendBookingConfirmation(email, bookingData);
                    successCount++;
                } catch (Exception e) {
                    failCount++;
                    System.err.println("Failed to send email to: " + email + " - " + e.getMessage());
                }
            }

            response.put("success", true);
            response.put("message", "Emails sent to " + successCount + " passengers");
            response.put("successCount", successCount);
            response.put("failCount", failCount);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to send emails: " + e.getMessage());
        }

        return ResponseEntity.ok(response);
    }
}