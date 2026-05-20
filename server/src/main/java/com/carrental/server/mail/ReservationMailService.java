package com.carrental.server.mail;

import com.carrental.core.domain.Invoice;
import com.carrental.core.domain.Reservation;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Sends transactional emails to customers. Currently:
 *   - reservation confirmation after public booking + simulated payment.
 *
 * Fire-and-forget: any failure is logged but never propagates to the request,
 * so a broken SMTP server can never block a successful booking.
 */
@Service
@Slf4j
public class ReservationMailService {

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;
    private final String fromAddress;
    private final String fromName;

    public ReservationMailService(JavaMailSender mailSender,
                                   SpringTemplateEngine templateEngine,
                                   @Value("${app.mail.from}") String fromAddress,
                                   @Value("${app.mail.from-name}") String fromName) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.fromAddress = fromAddress;
        this.fromName = fromName;
    }

    public void sendReservationConfirmation(Reservation reservation, Invoice invoice) {
        if (reservation == null || reservation.getCustomer() == null
                || reservation.getCustomer().getEmail() == null) {
            log.warn("Skipping reservation email: missing customer or email");
            return;
        }

        try {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy", new Locale("es", "ES"));

            Context ctx = new Context();
            ctx.setVariable("reservation", reservation);
            ctx.setVariable("invoice",     invoice);
            ctx.setVariable("vehicle",     reservation.getVehicle());
            ctx.setVariable("customer",    reservation.getCustomer());
            ctx.setVariable("startDateFmt", fmt.format(reservation.getStartDate()));
            ctx.setVariable("endDateFmt",   fmt.format(reservation.getEndDate()));

            String html = templateEngine.process("email/reservation-confirmation", ctx);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setFrom(fromAddress, fromName);
            helper.setTo(reservation.getCustomer().getEmail());
            helper.setSubject("Tu reserva " + reservation.getReservationNumber()
                    + " — CarFleet");
            helper.setText(html, true);

            mailSender.send(message);
            log.info("Reservation confirmation email sent to {}", reservation.getCustomer().getEmail());
        } catch (Exception e) {
            // Never break the user's flow because the mail server is down
            log.error("Failed to send reservation email to {}: {}",
                      reservation.getCustomer().getEmail(), e.getMessage());
        }
    }
}
