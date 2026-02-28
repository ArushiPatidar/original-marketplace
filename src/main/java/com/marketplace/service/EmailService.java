package com.marketplace.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    /**
     * Sends OTP email to the specified email address
     * @param toEmail Recipient email address
     * @param otp One-time password to send
     * @return true if email sent successfully, false otherwise
     */
    public boolean sendOtpEmail(String toEmail, String otp) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Your OTP for Authentication");
            message.setText(buildOtpEmailBody(otp));
            message.setFrom("noreply@marketplace.com");

            mailSender.send(message);
            return true;
        } catch (Exception e) {
            System.err.println("Error sending email: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Builds the email body with OTP
     * @param otp One-time password
     * @return Formatted email body
     */
    private String buildOtpEmailBody(String otp) {
        return "Dear User,\n\n" +
               "Your One-Time Password (OTP) for authentication is: " + otp + "\n\n" +
               "This OTP is valid for 5 minutes.\n\n" +
               "If you did not request this OTP, please ignore this email.\n\n" +
               "Thank you,\n" +
               "Marketplace Team";
    }

    /**
     * Sends OTP email with custom subject and message
     * @param toEmail Recipient email address
     * @param otp One-time password to send
     * @param subject Email subject
     * @param customMessage Custom message body
     * @return true if email sent successfully, false otherwise
     */
    public boolean sendCustomOtpEmail(String toEmail, String otp, String subject, String customMessage) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(customMessage + "\n\nYour OTP: " + otp);
            message.setFrom("noreply@marketplace.com");

            mailSender.send(message);
            return true;
        } catch (Exception e) {
            System.err.println("Error sending email: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}

