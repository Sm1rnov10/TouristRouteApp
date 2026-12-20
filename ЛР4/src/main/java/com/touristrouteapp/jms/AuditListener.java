package com.touristrouteapp.jms;

import com.touristrouteapp.entity.AuditLog;
import com.touristrouteapp.repository.AuditLogRepository;

import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.TextMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
public class AuditListener {

    private static final Logger logger =
            LoggerFactory.getLogger(AuditListener.class);

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    public AuditListener(
            AuditLogRepository auditLogRepository,
            ObjectMapper objectMapper) {

        this.auditLogRepository = auditLogRepository;
        this.objectMapper = objectMapper;
    }

    @JmsListener(
            destination = "${app.jms.topic}",
            subscription = "audit-subscription"
    )
    @Transactional
    public void receiveMessage(Message message)
            throws JMSException {

        if (!(message instanceof TextMessage textMessage)) {
            throw new IllegalArgumentException("Ожидается JMS TextMessage");
        }

        String contentType = message.getStringProperty("contentType");

        if (!"application/json".equals(contentType)) {
            throw new IllegalArgumentException("Неподдерживаемый тип содержимого JMS");
        }

        String json = textMessage.getText();

        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("Получено пустое JMS-сообщение");
        }

        EntityChangeEvent event;

        try {
            event = objectMapper.readValue(json, EntityChangeEvent.class);

        } catch (JacksonException e) {
            throw new IllegalArgumentException("Некорректный JSON JMS-события", e);
        }

        if (event == null) {
            throw new IllegalArgumentException("JMS-событие отсутствует");
        }

        event.validate();

        String entityType = event.getEntityType();

        if (!entityType.equals("Place")
                && !entityType.equals("Route")
                && !entityType.equals("RoutePlace")) {

            throw new IllegalArgumentException("Неизвестный тип сущности: " + entityType);
        }

        String headerEventId =
                message.getStringProperty("eventId");

        String headerOperation =
                message.getStringProperty("operation");

        String headerEntityType =
                message.getStringProperty("entityType");

        if (!event.getEventId().toString()
                .equals(headerEventId)
                || !event.getOperation()
                .equals(headerOperation)
                || !entityType.equals(headerEntityType)) {

            throw new IllegalArgumentException("Заголовки JMS не соответствуют событию");
        }

        validateJsonObject(
                event.getOldValues(),
                "oldValues"
        );

        validateJsonObject(
                event.getNewValues(),
                "newValues"
        );

        if (auditLogRepository.existsByEventId(
                event.getEventId())) {

            logger.info("JMS-событие {} уже записано в журнал", event.getEventId());

            return;
        }

        AuditLog auditLog = new AuditLog(
                event.getEventId(),
                event.getOperation(),
                event.getEntityType(),
                event.getEntityId(),
                event.getOldValues(),
                event.getNewValues(),
                event.getOccurredAt()
        );

        auditLogRepository.saveAndFlush(auditLog);

        logger.info("Событие записано в audit_log: " + "eventId={}, operation={}, " + "entityType={}, entityId={}",
                event.getEventId(),
                event.getOperation(),
                event.getEntityType(),
                event.getEntityId()
        );
    }

    private void validateJsonObject(
            String json,
            String fieldName) {

        if (json == null) {
            return;
        }

        try {
            JsonNode node = objectMapper.readTree(json);

            if (node == null || !node.isObject()) {
                throw new IllegalArgumentException(fieldName + " должен содержать JSON-объект");
            }

        } catch (JacksonException e) {
            throw new IllegalArgumentException("Некорректный JSON в поле " + fieldName, e);
        }
    }
}