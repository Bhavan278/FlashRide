package com.alpha.FlashRide.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {

	private static final Logger log = LoggerFactory.getLogger(MailService.class);

	@Autowired(required = false)
	private JavaMailSender javaMailServer;

	@Value("${mail.from:no-reply@flashride.local}")
	private String fromAddress;

	public void sendMail(String tomail, String subject, String message) {
		if (javaMailServer == null) {
			log.debug("SMTP not configured; skipping email to {} with subject '{}'", tomail, subject);
			return;
		}
		if (tomail == null || tomail.isBlank()) {
			return;
		}
		try {
			SimpleMailMessage mail = new SimpleMailMessage();
			mail.setTo(tomail);
			mail.setSubject(subject);
			mail.setFrom(fromAddress);
			mail.setText(message);
			javaMailServer.send(mail);
		} catch (Exception e) {
			log.warn("Failed to send email to {}: {}", tomail, e.getMessage());
		}
	}
}