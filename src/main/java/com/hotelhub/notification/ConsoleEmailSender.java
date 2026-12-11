package com.hotelhub.notification;

public class ConsoleEmailSender implements EmailSender {
    @Override
    public void send(String to, String subject, String body) {
        System.out.println("[EMAIL -> " + to + "] " + subject + ": " + body);
    }
}