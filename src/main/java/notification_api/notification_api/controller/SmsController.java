package notification_api.notification_api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import notification_api.notification_api.dto.request.SmsRequest;
import notification_api.notification_api.dto.response.ApiResponse;
import notification_api.notification_api.service.SmsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notify/sms")
@RequiredArgsConstructor
public class SmsController {

    private final SmsService smsService;  // ✅ This should be from service package

    @PostMapping("/send")
    public ResponseEntity<ApiResponse> sendSms(@Valid @RequestBody SmsRequest request) {
        return ResponseEntity.ok(smsService.sendSms(request));
    }

    @PostMapping("/otp")
    public ResponseEntity<ApiResponse> sendOtpViaSms(
            @RequestParam String phoneNumber,
            @RequestParam String otp) {
        return ResponseEntity.ok(smsService.sendOtpViaSms(phoneNumber, otp));
    }

    @PostMapping("/booking-confirmation")
    public ResponseEntity<ApiResponse> sendBookingConfirmation(
            @RequestParam String phoneNumber,
            @RequestParam String pnr,
            @RequestParam String flightNumber,
            @RequestParam String sourceCode,
            @RequestParam String destCode,
            @RequestParam String departureTime) {
        return ResponseEntity.ok(smsService.sendBookingConfirmationSms(
                phoneNumber, pnr, flightNumber, sourceCode, destCode, departureTime
        ));
    }

    @PostMapping("/flight-delay")
    public ResponseEntity<ApiResponse> sendFlightDelay(
            @RequestParam String phoneNumber,
            @RequestParam String flightNumber,
            @RequestParam String sourceCode,
            @RequestParam String destCode,
            @RequestParam int delayMinutes,
            @RequestParam String newDepartureTime) {
        return ResponseEntity.ok(smsService.sendFlightDelaySms(
                phoneNumber, flightNumber, sourceCode, destCode, delayMinutes, newDepartureTime
        ));
    }

    @PostMapping("/booking-cancellation")
    public ResponseEntity<ApiResponse> sendBookingCancellation(
            @RequestParam String phoneNumber,
            @RequestParam String pnr,
            @RequestParam String flightNumber) {
        return ResponseEntity.ok(smsService.sendBookingCancellationSms(
                phoneNumber, pnr, flightNumber
        ));
    }

    @PostMapping("/checkin-reminder")
    public ResponseEntity<ApiResponse> sendCheckInReminder(
            @RequestParam String phoneNumber,
            @RequestParam String pnr,
            @RequestParam String flightNumber,
            @RequestParam String departureTime,
            @RequestParam String checkInLink) {
        return ResponseEntity.ok(smsService.sendCheckInReminderSms(
                phoneNumber, pnr, flightNumber, departureTime, checkInLink
        ));
    }
}