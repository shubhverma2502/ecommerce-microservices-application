package com.ecommerce.notificationservice.service;

import com.ecommerce.notificationservice.entity.Notification;
import com.ecommerce.notificationservice.enums.NotificationTypeEnum;
import com.ecommerce.notificationservice.helper.EmailTemplateHelper;
import com.ecommerce.notificationservice.payload.NotificationRequest;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;
    private final EmailTemplateHelper emailTemplateHelper;

    @Async
    public void sendEmail(String recipient,
                          String subject,
                          String html){

        try {

            MimeMessage mimeMessage = mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(mimeMessage, true);

            helper.setTo(recipient);
            helper.setSubject(subject);
            helper.setText(html, true);

            mailSender.send(mimeMessage);

        } catch (MessagingException ex) {
            throw new RuntimeException("Failed to send email", ex);
        }

    }

    public String generateEmailBody(NotificationRequest request) {

        Context context = emailTemplateHelper.buildContext(request);

        return templateEngine.process(
                emailTemplateHelper.getTemplate(request.getNotificationType()),
                context);
    }


}
