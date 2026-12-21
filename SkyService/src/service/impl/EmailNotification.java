package service.impl;

import service.NotificationService;

public class EmailNotification implements NotificationService {
    @Override
    public void sendNotification(String message, String recipient) {
        if (!isValidEmail(recipient)) {
            System.out.println("[WARNING] Некорректный email: " + recipient + ". Письмо не отправлено.");
            return;
        }
        System.out.println("[EMAIL] На адрес " + recipient + " отправлено письмо: " + message);
    }

    private boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        int at = email.indexOf('@');
        return at > 0 && email.indexOf('.', at) > at + 1;
    }
}
