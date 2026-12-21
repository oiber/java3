package org.sky.service.service.impl;
import org.sky.service.service.NotificationService;
public class EmailNotification implements NotificationService {
    public void sendNotification(String message,String contact) {
        System.out.println("Email [" + contact + "]: " + message);
    }
}
