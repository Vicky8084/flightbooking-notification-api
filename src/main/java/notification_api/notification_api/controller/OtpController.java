package notification_api.notification_api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import notification_api.notification_api.dto.request.OtpRequest;
import notification_api.notification_api.dto.request.OtpVerifyRequest;
import notification_api.notification_api.dto.response.ApiResponse;
import notification_api.notification_api.service.OtpService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notify/otp")
@RequiredArgsConstructor
public class OtpController {

    private final OtpService otpService;

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse> generateOtp(@Valid @RequestBody OtpRequest request) {
        return ResponseEntity.ok(otpService.generateAndSendOtp(request));
    }

    @PostMapping("/verify")
    public ResponseEntity<ApiResponse> verifyOtp(@Valid @RequestBody OtpVerifyRequest request) {
        return ResponseEntity.ok(otpService.verifyOtp(request));
    }

    @PostMapping("/resend")
    public ResponseEntity<ApiResponse> resendOtp(@Valid @RequestBody OtpRequest request) {
        return ResponseEntity.ok(otpService.resendOtp(request));
    }
}
