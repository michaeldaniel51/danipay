package com.dannycodes.danipay.notification.sms;

public interface SmsSender {
	void send(String toPhone, String message);
}

