
package com.example.employeemanagement.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // Common method to send HTML emails
    public void sendHtmlEmail(
            String to,
            String subject,
            String htmlContent) {

        try {
            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(senderEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(message);

        } catch (MessagingException exception) {
            throw new IllegalStateException(
                    "Unable to create email message", exception
            );
        }
    }

    // 1. Employee welcome email
    public void sendWelcomeEmail(
            String email,
            String employeeName) {

        String html = """
                <html>
                <body>
                    <h2>Welcome to Our Organization!</h2>
                    <p>Hello %s,</p>
                    <p>Your employee profile has been successfully created.</p>
                    <p>We are happy to have you as part of our team.</p>
                    <br>
                    <p>Regards,<br>HR Team</p>
                </body>
                </html>
                """.formatted(escapeHtml(employeeName));

        sendHtmlEmail(
                email,
                "Welcome to Our Organization",
                html
        );
    }

    // 2. Leave application confirmation
    public void sendLeaveAppliedEmail(
            String email,
            String employeeName,
            String leaveType,
            String startDate,
            String endDate) {

        String html = """
                <html>
                <body>
                    <h2>Leave Application Submitted</h2>
                    <p>Hello %s,</p>
                    <p>Your leave application has been submitted successfully.</p>
                    <p><b>Leave Type:</b> %s</p>
                    <p><b>Start Date:</b> %s</p>
                    <p><b>End Date:</b> %s</p>
                    <p><b>Status:</b> Pending</p>
                    <br>
                    <p>Regards,<br>HR Team</p>
                </body>
                </html>
                """.formatted(
                escapeHtml(employeeName),
                escapeHtml(leaveType),
                escapeHtml(startDate),
                escapeHtml(endDate)
        );

        sendHtmlEmail(
                email,
                "Leave Application Submitted",
                html
        );
    }

    // 3. Leave approval notification
    public void sendLeaveApprovalEmail(
            String email,
            String employeeName,
            String startDate,
            String endDate) {

        String html = """
                <html>
                <body>
                    <h2>Leave Approved</h2>
                    <p>Hello %s,</p>
                    <p>Your leave request has been approved.</p>
                    <p><b>Start Date:</b> %s</p>
                    <p><b>End Date:</b> %s</p>
                    <br>
                    <p>Regards,<br>HR Team</p>
                </body>
                </html>
                """.formatted(
                escapeHtml(employeeName),
                escapeHtml(startDate),
                escapeHtml(endDate)
        );

        sendHtmlEmail(
                email,
                "Your Leave Request Has Been Approved",
                html
        );
    }

    // 4. Leave rejection notification
    public void sendLeaveRejectionEmail(
            String email,
            String employeeName,
            String startDate,
            String endDate,
            String adminComment) {

        String html = """
                <html>
                <body>
                    <h2>Leave Request Rejected</h2>
                    <p>Hello %s,</p>
                    <p>Unfortunately, your leave request has been rejected.</p>
                    <p><b>Start Date:</b> %s</p>
                    <p><b>End Date:</b> %s</p>
                    <p><b>Admin Comment:</b> %s</p>
                    <br>
                    <p>Regards,<br>HR Team</p>
                </body>
                </html>
                """.formatted(
                escapeHtml(employeeName),
                escapeHtml(startDate),
                escapeHtml(endDate),
                escapeHtml(adminComment)
        );

        sendHtmlEmail(
                email,
                "Your Leave Request Has Been Rejected",
                html
        );
    }

    // Prevent HTML injection in dynamic values
    private String escapeHtml(String value) {

        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
