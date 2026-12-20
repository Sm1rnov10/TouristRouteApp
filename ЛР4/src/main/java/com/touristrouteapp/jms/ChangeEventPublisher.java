package com.touristrouteapp.jms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

@Service
public class ChangeEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(ChangeEventPublisher.class);

    private final JmsTemplate jmsTemplate;
    private final ObjectMapper objectMapper;
    private final String topicName;

    public ChangeEventPublisher(
            JmsTemplate jmsTemplate,
            ObjectMapper objectMapper,
            @Value("${app.jms.topic:tourist.events}")
            String topicName) {

        this.jmsTemplate = jmsTemplate;
        this.objectMapper = objectMapper;
        this.topicName = topicName;
    }

    public void publish(EntityChangeEvent event) {

        if (event == null) {
            throw new IllegalArgumentException("JMS-событие не может быть null");
        }

        event.validate();

        String json;

        try {
            json = objectMapper.writeValueAsString(event);
        } catch (JacksonException e) {
            throw new IllegalStateException("Ошибка преобразования JMS-события в JSON", e);
        }

        UUID eventId = event.getEventId();
        String operation = event.getOperation();
        String entityType = event.getEntityType();

        if (TransactionSynchronizationManager
                .isActualTransactionActive()
                && TransactionSynchronizationManager
                .isSynchronizationActive()) {

            TransactionSynchronizationManager
                    .registerSynchronization(
                            new TransactionSynchronization() {

                                @Override
                                public void afterCommit() {
                                    sendMessage(json, eventId, operation, entityType);
                                }
                            });

        } else {

            sendMessage(json, eventId, operation, entityType);
        }
    }

    private void sendMessage(
            String json,
            UUID eventId,
            String operation,
            String entityType) {

        jmsTemplate.convertAndSend(
                topicName,
                json,
                message -> {

                    message.setStringProperty(
                            "contentType",
                            "application/json"
                    );

                    message.setStringProperty(
                            "eventId",
                            eventId.toString()
                    );

                    message.setStringProperty(
                            "operation",
                            operation
                    );

                    message.setStringProperty(
                            "entityType",
                            entityType
                    );

                    message.setJMSCorrelationID(
                            eventId.toString()
                    );

                    return message;
                }
        );

        logger.info(
                "JMS-событие отправлено: " +
                        "eventId={}, operation={}, " +
                        "entityType={}, topic={}",
                eventId,
                operation,
                entityType,
                topicName
        );
    }
}