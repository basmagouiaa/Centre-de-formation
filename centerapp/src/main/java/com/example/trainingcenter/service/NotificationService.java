package com.example.trainingcenter.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
// import org.springframework.mail.SimpleMailMessage;
// import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    // JavaMailSender is wired but we will mostly log to console for "mock" behavior
    // Unless the user configures SMTP, this might fail at startup if not handled.
    // We'll use SLF4J to log the "Simulation".

    public void sendEnrollmentEmail(String studentEmail, String courseTitle) {
        String subject = "Confirmation d'inscription - " + courseTitle;
        String body = "Bonjour,\n\nVous avez été inscrit au cours : " + courseTitle + ".\n\nBonne chance !";

        simulateEmail(studentEmail, subject, body);
    }

    public void sendGradingEmail(String studentEmail, String courseTitle, Double grade) {
        String subject = "Nouvelle note disponible - " + courseTitle;
        String body = "Bonjour,\n\nVotre note pour le cours " + courseTitle + " a été publiée : " + grade
                + "/20.\n\nConsultez votre dashboard.";

        simulateEmail(studentEmail, subject, body);
    }

    public void notifyTrainerOnEnrollment(String trainerEmail, String studentName, String courseTitle) {
        String subject = "Nouvel étudiant inscrit - " + courseTitle;
        String body = "Bonjour,\n\nL'étudiant " + studentName + " s'est inscrit à votre cours : " + courseTitle + ".";

        simulateEmail(trainerEmail, subject, body);
    }

    private void simulateEmail(String to, String subject, String body) {
        log.info("--- SIMULATION D'EMAIL ---");
        log.info("À: {}", to);
        log.info("Objet: {}", subject);
        log.info("Contenu: {}", body);
        log.info("--------------------------");

        // Uncomment below if real SMTP is configured in application.yml
        /*
         * try {
         * SimpleMailMessage message = new SimpleMailMessage();
         * message.setTo(to);
         * message.setSubject(subject);
         * message.setText(body);
         * mailSender.send(message);
         * } catch (Exception e) {
         * log.error("Failed to send real email: {}", e.getMessage());
         * }
         */
    }
}
