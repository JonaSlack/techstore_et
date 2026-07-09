package com.techstore.api.service.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {

    private final SqsAsyncClient sqsAsyncClient;
    private final ObjectMapper objectMapper;

    @Value("${aws.sqs.audit-queue-url}")
    private String auditQueueUrl;

    @Async
    public void enviarEvento(AuditEvent evento) {
        if (auditQueueUrl == null || auditQueueUrl.isBlank()) {
            log.warn("No se envió auditoría a SQS porque AWS_SQS_AUDIT_QUEUE_URL no está configurada. Evento: {}", evento);
            return;
        }

        try {
            String mensajeJson = objectMapper.writeValueAsString(evento);

            SendMessageRequest request = SendMessageRequest.builder()
                    .queueUrl(auditQueueUrl)
                    .messageBody(mensajeJson)
                    .build();

            sqsAsyncClient.sendMessage(request)
                    .thenAccept(response -> log.info("Evento de auditoría enviado a SQS. MessageId={}", response.messageId()))
                    .exceptionally(error -> {
                        log.error("Error enviando evento de auditoría a SQS", error);
                        return null;
                    });

        } catch (Exception e) {
            log.error("Error preparando evento de auditoría", e);
        }
    }
}
