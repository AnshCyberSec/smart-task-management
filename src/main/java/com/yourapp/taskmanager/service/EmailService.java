package com.yourapp.taskmanager.service;

public interface EmailService {

    void sendPasswordResetEmail(String to, String token);

    void sendEmailVerificationEmail(String to, String token);

    void sendTaskReminderEmail(String to, String taskTitle, String dueDate);

    void sendWelcomeEmail(String to, String username);
}