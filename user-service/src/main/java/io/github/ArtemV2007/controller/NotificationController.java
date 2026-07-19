package io.github.ArtemV2007.controller;

import io.github.ArtemV2007.dto.UserEvent;
import io.github.ArtemV2007.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Уведомления", description = "API для прямой отправки email-сообщений в обход брокера Kafka")
public class NotificationController {

    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);
    private final EmailService emailService;

    public NotificationController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/send")
    @Operation(summary = "Отправить прямое email-уведомление", description = "Формирует и отправляет email-сообщение (CREATE/DELETE) на указанный ящик напрямую через SMTP-протокол")
    @ApiResponse(responseCode = "200", description = "Уведомление успешно поставлено в очередь отправки почтового сервера")
    @ApiResponse(responseCode = "400", description = "Переданы невалидные данные или пустые поля")
    public ResponseEntity<Void> sendDirectNotification(@Valid @RequestBody UserEvent event) {
        logger.info("Вызвано прямое API уведомлений: Действие = {}, Email = {}", event.action(), event.email());
        emailService.sendNotification(event.email(), event.action());
        return ResponseEntity.ok().build();
    }
}
