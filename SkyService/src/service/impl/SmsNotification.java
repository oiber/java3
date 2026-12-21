package service.impl;

import service.NotificationService;

public class SmsNotification implements NotificationService {
    private static final int MIN_PHONE_LENGTH = 11;

    @Override
    public void sendNotification(String message, String recipient) {
        if (!isValidPhone(recipient)) {
            System.out.println("[WARNING] Некорректный номер: " + recipient + ". SMS не отправлено.");
            return;
        }
        System.out.println("[SMS] На номер " + recipient + " отправлено сообщение: " + message);
    }

    private boolean isValidPhone(String phone) {
        return phone != null
                && (phone.startsWith("+7") || phone.startsWith("8"))
                && phone.length() >= MIN_PHONE_LENGTH;
    }
}
