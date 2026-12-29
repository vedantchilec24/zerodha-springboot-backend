package com.zerodha.zerodha_backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendOtpEmail(String email, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(email);
        message.setSubject("Zerodha - Password Reset OTP");

        message.setText(
            "Hello,\n\n" +
            "Your OTP for password reset is: " + otp +
            "\n\nThis OTP is valid for 5 minutes." +
            "\n\nDo not share this OTP with anyone.\n\n" +
            "Thank you,\nZerodha Team"
        );

        mailSender.send(message);
    }
}