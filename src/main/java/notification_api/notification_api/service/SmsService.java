package notification_api.notification_api.service;

import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import notification_api.notification_api.config.TwilioConfig;
import notification_api.notification_api.dto.request.SmsRequest;
import notification_api.notification_api.dto.response.ApiResponse;
import notification_api.notification_api.exception.CustomExceptions;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class SmsService {

    private final TwilioConfig twilioConfig;

    public ApiResponse sendSms(SmsRequest request) {
        try {
            String phoneNumber = formatPhoneNumber(request.getPhoneNumber());

            if (twilioConfig.isProductionMode()) {
                Message message = Message.creator(
                        new PhoneNumber(phoneNumber),
                        new PhoneNumber(twilioConfig.getTwilioPhoneNumber()),
                        request.getMessage()
                ).create();

                log.info("✅ SMS sent successfully to: {} - SID: {}",
                        request.getPhoneNumber(), message.getSid());

                return ApiResponse.success(
                        "SMS sent successfully to " + request.getPhoneNumber(),
                        message.getSid()
                );
            } else {
                log.info("📱 [DEMO] SMS would be sent to: {} - Message: {}",
                        request.getPhoneNumber(), request.getMessage());
                log.info("   To send actual SMS, configure Twilio credentials and set sms.mode=production");

                return ApiResponse.success(
                        "SMS would be sent to " + request.getPhoneNumber() +
                                " (Demo mode - Actual SMS requires Twilio configuration)"
                );
            }

        } catch (Exception e) {
            log.error("❌ Failed to send SMS to: {}", request.getPhoneNumber(), e);
            throw new CustomExceptions.SmsSendingException(
                    "Failed to send SMS: " + e.getMessage()
            );
        }
    }

    public ApiResponse sendOtpViaSms(String phoneNumber, String otp) {
        String message = String.format(
                "🔐 Your AirNova verification code is: %s. Valid for 10 minutes. Do not share this code with anyone.",
                otp
        );

        SmsRequest request = new SmsRequest();
        request.setPhoneNumber(phoneNumber);
        request.setMessage(message);

        return sendSms(request);
    }

    public ApiResponse sendBookingConfirmationSms(String phoneNumber, String pnr, String flightNumber,
                                                  String sourceCode, String destCode, String departureTime) {
        String message = String.format(
                "✈️ AirNova Booking Confirmed! PNR: %s | Flight: %s | From: %s To: %s | Departure: %s",
                pnr, flightNumber, sourceCode, destCode, departureTime
        );

        SmsRequest request = new SmsRequest();
        request.setPhoneNumber(phoneNumber);
        request.setMessage(message);

        return sendSms(request);
    }

    public ApiResponse sendFlightDelaySms(String phoneNumber, String flightNumber,
                                          String sourceCode, String destCode,
                                          int delayMinutes, String newDepartureTime) {
        String message = String.format(
                "⚠️ AirNova Alert: Flight %s from %s to %s is delayed by %d minutes. New departure: %s",
                flightNumber, sourceCode, destCode, delayMinutes, newDepartureTime
        );

        SmsRequest request = new SmsRequest();
        request.setPhoneNumber(phoneNumber);
        request.setMessage(message);

        return sendSms(request);
    }

    public ApiResponse sendBookingCancellationSms(String phoneNumber, String pnr, String flightNumber) {
        String message = String.format(
                "❌ AirNova Booking Cancelled: PNR %s for flight %s has been cancelled.",
                pnr, flightNumber
        );

        SmsRequest request = new SmsRequest();
        request.setPhoneNumber(phoneNumber);
        request.setMessage(message);

        return sendSms(request);
    }

    public ApiResponse sendCheckInReminderSms(String phoneNumber, String pnr, String flightNumber,
                                              String departureTime, String checkInLink) {
        String message = String.format(
                "🔔 AirNova Check-in Reminder: Flight %s (PNR: %s) departs at %s. Check-in now: %s",
                flightNumber, pnr, departureTime, checkInLink
        );

        SmsRequest request = new SmsRequest();
        request.setPhoneNumber(phoneNumber);
        request.setMessage(message);

        return sendSms(request);
    }

    private String formatPhoneNumber(String phoneNumber) {
        String cleaned = phoneNumber.replaceAll("[^0-9]", "");

        if (cleaned.startsWith("0")) {
            cleaned = "+91" + cleaned.substring(1);
        } else if (cleaned.length() == 10) {
            cleaned = "+91" + cleaned;
        } else if (cleaned.startsWith("91") && cleaned.length() == 12) {
            cleaned = "+" + cleaned;
        } else if (!cleaned.startsWith("+")) {
            cleaned = "+" + cleaned;
        }

        return cleaned;
    }
}