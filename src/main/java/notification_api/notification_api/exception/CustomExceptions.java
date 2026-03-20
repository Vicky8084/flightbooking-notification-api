package notification_api.notification_api.exception;

public class CustomExceptions {

    public static class EmailSendingException extends RuntimeException {
        public EmailSendingException(String message) {
            super(message);
        }
    }

    public static class OtpGenerationException extends RuntimeException {
        public OtpGenerationException(String message) {
            super(message);
        }
    }

    public static class OtpVerificationException extends RuntimeException {
        public OtpVerificationException(String message) {
            super(message);
        }
    }

    public static class InvalidOtpException extends RuntimeException {
        public InvalidOtpException(String message) {
            super(message);
        }
    }

    public static class OtpExpiredException extends RuntimeException {
        public OtpExpiredException(String message) {
            super(message);
        }
    }

    public static class SmsSendingException extends RuntimeException {
        public SmsSendingException(String message) {
            super(message);
        }

        public SmsSendingException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public static class TemplateNotFoundException extends RuntimeException {
        public TemplateNotFoundException(String message) {
            super(message);
        }
    }
}