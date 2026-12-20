package com.touristrouteapp.jms;

import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.TextMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
public class NotificationListener {

    private static final Logger logger =
            LoggerFactory.getLogger(NotificationListener.class);

    private final ObjectMapper objectMapper;
    private final JavaMailSender mailSender;

    private final String senderAddress;
    private final String recipientAddress;
    private final double costThreshold;

    public NotificationListener(
            ObjectMapper objectMapper,
            JavaMailSender mailSender,
            @Value("${app.mail.from}") String senderAddress,
            @Value("${app.mail.to}") String recipientAddress,
            @Value("${app.mail.cost-threshold:3000}")
            double costThreshold) {

        this.objectMapper = objectMapper;
        this.mailSender = mailSender;
        this.senderAddress = senderAddress;
        this.recipientAddress = recipientAddress;
        this.costThreshold = costThreshold;
    }

    @JmsListener(
            destination = "${app.jms.topic}",
            subscription = "notification-subscription",
            containerFactory = "notificationJmsListenerContainerFactory"
    )
    public void receiveMessage(Message message)
            throws JMSException {

        if (!(message instanceof TextMessage textMessage)) {
            throw new IllegalArgumentException("Ожидается JMS TextMessage");
        }

        String contentType =
                message.getStringProperty("contentType");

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
            throw new IllegalArgumentException("Некорректный JSON JMS-сообщения", e);
        }

        if (event == null) {
            throw new IllegalArgumentException("Событие отсутствует");
        }

        event.validate();

        if (!event.getEventId().toString().equals(
                message.getStringProperty("eventId"))
                ||
                !event.getOperation().equals(
                        message.getStringProperty("operation"))
                ||
                !event.getEntityType().equals(
                        message.getStringProperty("entityType"))) {

            throw new IllegalArgumentException("Заголовки JMS не соответствуют событию");
        }

        if (!"Place".equals(event.getEntityType())) {
            return;
        }

        if (!"INSERT".equals(event.getOperation()) && !"UPDATE".equals(event.getOperation())) {
            return;
        }

        JsonNode newValues = parseJson(event.getNewValues());

        JsonNode costNode = newValues.get("cost");

        if (costNode == null || !costNode.isNumber()) {
            throw new IllegalArgumentException("В событии отсутствует числовое поле cost");
        }

        double newCost = costNode.doubleValue();

        if (!Double.isFinite(newCost) || newCost < costThreshold) {

            logger.info(
                    "Уведомление не требуется: placeId={}, cost={}",
                    event.getEntityId(),
                    newCost
            );

            return;
        }

        JsonNode nameNode = newValues.get("name");

        String placeName = nameNode != null && !nameNode.isNull()
                        ? nameNode.asText()
                        : "Без названия";

        String oldCostText = "Не указана";

        if ("UPDATE".equals(event.getOperation())
                && event.getOldValues() != null) {

            JsonNode oldValues =
                    parseJson(event.getOldValues());

            JsonNode oldCostNode = oldValues.get("cost");

            if (oldCostNode != null && oldCostNode.isNumber()) {

                oldCostText = oldCostNode.asText() + " руб.";
            }
        }

        SimpleMailMessage email = new SimpleMailMessage();

        email.setFrom(senderAddress);
        email.setTo(recipientAddress);

        email.setSubject("TouristRouteApp: уведомление о стоимости места");

        StringBuilder body = new StringBuilder();

        body.append("Уведомление TouristRouteApp\n\n");

        body.append("Туристическое место: ").append(placeName).append("\n");

        body.append("ID места: ").append(event.getEntityId()).append("\n");

        body.append("Тип операции: ").append(event.getOperation()).append("\n");

        if ("UPDATE".equals(event.getOperation())) {
            body.append("Предыдущая стоимость: ")
                    .append(oldCostText)
                    .append("\n");
        }

        body.append("Текущая стоимость: ").append(newCost).append(" руб.\n");

        body.append("Порог уведомления: ").append(costThreshold).append(" руб.\n\n");

        body.append("Дата события: ").append(event.getOccurredAt()).append("\n");

        body.append("ID события: ").append(event.getEventId()).append("\n");

        email.setText(body.toString());

        mailSender.send(email);

        logger.info(
                "Email отправлен: eventId={}, placeId={}, cost={}, recipient={}",
                event.getEventId(),
                event.getEntityId(),
                newCost,
                recipientAddress
        );
    }

    private JsonNode parseJson(String json) {

        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("JSON-данные отсутствуют");
        }

        try {
            JsonNode node = objectMapper.readTree(json);

            if (node == null || !node.isObject()) {
                throw new IllegalArgumentException("Ожидается JSON-объект");
            }

            return node;

        } catch (JacksonException e) {
            throw new IllegalArgumentException("Некорректный JSON события", e);
        }
    }
}