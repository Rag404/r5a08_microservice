package iut.r5a08.ms_notification.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import iut.r5a08.ms_notification.event.ProximityViolationEvent;

class EmailNotificationServiceTest {

	private JavaMailSender mailSender;
	private EmailNotificationService service;
	private final ProximityViolationEvent violation =
			new ProximityViolationEvent("123", "456", 85.4, 100, Instant.parse("2026-01-10T10:15:31Z"));

	@BeforeEach
	void setUp() {
		mailSender = mock(JavaMailSender.class);
		service = new EmailNotificationService(mailSender, "alertes@r5a08.local", "admin@r5a08.local");
	}

	@Test
	void envoieUnEmailALAdministrateur() {
		service.notifyAdmin(violation);

		ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
		verify(mailSender).send(captor.capture());
		assertThat(captor.getValue().getTo()).containsExactly("admin@r5a08.local");
	}

	@Test
	void leContenuContientLesIdentifiantsEtLaDistance() {
		SimpleMailMessage message = service.buildMessage(violation);

		assertThat(message.getSubject()).contains("123", "456");
		assertThat(message.getText()).contains("123", "456", "85 m", "100 m", "10/01/2026");
	}

	@Test
	void uneErreurSmtpNeFaitPasPlanterLeConsommateur() {
		doThrow(new MailSendException("SMTP indisponible")).when(mailSender).send(any(SimpleMailMessage.class));

		service.notifyAdmin(violation);
	}
}
