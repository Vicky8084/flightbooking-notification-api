package notification_api.notification_api.service;

import notification_api.notification_api.dto.request.OtpRequest;
import notification_api.notification_api.dto.request.OtpVerifyRequest;
import notification_api.notification_api.dto.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import notification_api.notification_api.exception.CustomExceptions;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpService {

    private final StringRedisTemplate redisTemplate;
    private final EmailService emailService;

    @Value("${otp.expiry-minutes}")
    private int otpExpiryMinutes;

    @Value("${otp.length}")
    private int otpLength;

    private static final String OTP_KEY_PREFIX = "OTP:";
    private static final String ATTEMPTS_KEY_PREFIX = "OTP_ATTEMPTS:";
    private static final int MAX_ATTEMPTS = 3;

    public ApiResponse generateAndSendOtp(OtpRequest request) {
        log.info("Generating OTP for email: {}", request.getEmail());

        try {
            // Generate OTP
            String otp = RandomStringUtils.randomNumeric(otpLength);

            // Store in Redis
            String otpKey = OTP_KEY_PREFIX + request.getEmail();
            redisTemplate.opsForValue().set(otpKey, otp, otpExpiryMinutes, TimeUnit.MINUTES);

            // Reset attempts counter
            String attemptsKey = ATTEMPTS_KEY_PREFIX + request.getEmail();
            redisTemplate.delete(attemptsKey);

            // Send OTP via email
            emailService.sendOtpEmail(request.getEmail(), request.getName(), otp);

            log.info("✅ OTP generated and sent to: {}", request.getEmail());

            return ApiResponse.success(
                    "OTP sent successfully to " + request.getEmail(),
                    Map.of("expiryMinutes", otpExpiryMinutes)
            );

        } catch (Exception e) {
            log.error("❌ Failed to generate OTP for: {}", request.getEmail(), e);
            throw new CustomExceptions.OtpGenerationException(
                    "Failed to generate OTP: " + e.getMessage()
            );
        }
    }

    public ApiResponse verifyOtp(OtpVerifyRequest request) {
        log.info("Verifying OTP for email: {}", request.getEmail());

        String otpKey = OTP_KEY_PREFIX + request.getEmail();
        String attemptsKey = ATTEMPTS_KEY_PREFIX + request.getEmail();

        // Check attempts
        String attemptsStr = redisTemplate.opsForValue().get(attemptsKey);
        int attempts = attemptsStr != null ? Integer.parseInt(attemptsStr) : 0;

        if (attempts >= MAX_ATTEMPTS) {
            log.warn("Max attempts exceeded for email: {}", request.getEmail());
            throw new CustomExceptions.OtpVerificationException(
                    "Maximum attempts exceeded. Please request a new OTP."
            );
        }

        // Get stored OTP
        String storedOtp = redisTemplate.opsForValue().get(otpKey);

        if (storedOtp == null) {
            log.warn("OTP expired for email: {}", request.getEmail());
            throw new CustomExceptions.OtpExpiredException(
                    "OTP has expired. Please request a new one."
            );
        }

        if (!storedOtp.equals(request.getOtp())) {
            // Increment attempts
            attempts++;
            redisTemplate.opsForValue().set(attemptsKey, String.valueOf(attempts), 1, TimeUnit.HOURS);

            log.warn("Invalid OTP for email: {}, attempts left: {}", request.getEmail(), MAX_ATTEMPTS - attempts);
            throw new CustomExceptions.InvalidOtpException(
                    "Invalid OTP. " + (MAX_ATTEMPTS - attempts) + " attempts left."
            );
        }

        // OTP verified - delete from storage
        redisTemplate.delete(otpKey);
        redisTemplate.delete(attemptsKey);

        log.info("✅ OTP verified successfully for: {}", request.getEmail());

        return ApiResponse.success("OTP verified successfully");
    }

    public ApiResponse resendOtp(OtpRequest request) {
        log.info("Resending OTP for email: {}", request.getEmail());

        // Delete old OTP
        String otpKey = OTP_KEY_PREFIX + request.getEmail();
        redisTemplate.delete(otpKey);

        // Generate and send new OTP
        return generateAndSendOtp(request);
    }
}