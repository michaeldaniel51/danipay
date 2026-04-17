package com.dannycodes.danipay.notification.email;

public interface EmailSender {
	void send(String toEmail, String subject, String body);
}

