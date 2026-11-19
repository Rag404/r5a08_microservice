package iut.r5a08.ms_notification.service;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import iut.r5a08.ms_notification.event.ProximityViolationEvent;

/**
 * Envoie un email à l'administrateur pour chaque violation de proximité.
 */
@Service
public class EmailNotificationService {

	private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);
	private static final DateTimeFormatter DATE_FORMAT =
			DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm:ss z", Locale.FRANCE).withZone(ZoneId.of("Europe/Paris"));

	private final JavaMailSender mailSender;
	private final String from;
	private final String adminEmail;

	public EmailNotificationService(JavaMailSender mailSender,
			@Value("${app.notification.from}") String from,
			@Value("${app.notification.admin-email}") String adminEmail) {
		this.mailSender = mailSender;
		this.from = from;
		this.adminEmail = adminEmail;
	}

	public void notifyAdmin(ProximityViolationEvent violation) {
		SimpleMailMessage message = buildMessage(violation);
		try {
			mailSender.send(message);
			log.info("Email envoyé à {} : violation {} / {}", adminEmail, violation.userId(), violation.otherUserId());
		} catch (MailException e) {
			log.error("Échec d'envoi de l'email pour la violation {} / {}",
					violation.userId(), violation.otherUserId(), e);
		}
	}

	SimpleMailMessage buildMessage(ProximityViolationEvent violation) {
		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(from);
		message.setTo(adminEmail);
		message.setSubject("[Alerte] Violation de proximité entre les utilisateurs "
				+ violation.userId() + " et " + violation.otherUserId());
		message.setText("""
				Une violation de règle d'éloignement a été détectée.

				Utilisateur        : %s
				Autre utilisateur  : %s
				Distance mesurée   : %.0f m
				Seuil à respecter  : %.0f m
				Détectée le        : %s
				""".formatted(
				violation.userId(),
				violation.otherUserId(),
				violation.distance(),
				violation.threshold(),
				violation.timestamp() != null ? DATE_FORMAT.format(violation.timestamp()) : "inconnu"));
		return message;
	}
}
