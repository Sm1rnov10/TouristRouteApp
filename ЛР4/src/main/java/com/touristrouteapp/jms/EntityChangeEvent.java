package com.touristrouteapp.jms;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

public class EntityChangeEvent {

    private UUID eventId;

    private String operation;

    private String entityType;

    private Long entityId;

    private String oldValues;

    private String newValues;

    private OffsetDateTime occurredAt;

    public EntityChangeEvent() {
    }

    public EntityChangeEvent(
            String operation,
            String entityType,
            Long entityId,
            String oldValues,
            String newValues) {

        this.eventId = UUID.randomUUID();
        this.operation = operation;
        this.entityType = entityType;
        this.entityId = entityId;
        this.oldValues = oldValues;
        this.newValues = newValues;
        this.occurredAt = OffsetDateTime.now(ZoneOffset.UTC);
        validate();
    }

    public void validate() {

        if (eventId == null) {
            throw new IllegalArgumentException(
                    "Не указан идентификатор события"
            );
        }

        if (operation == null ||
                (!operation.equals("INSERT") &&
                        !operation.equals("UPDATE") &&
                        !operation.equals("DELETE"))) {

            throw new IllegalArgumentException(
                    "Недопустимый тип операции"
            );
        }

        if (entityType == null ||
                entityType.isBlank()) {

            throw new IllegalArgumentException(
                    "Не указан тип сущности"
            );
        }

        if (entityId == null) {
            throw new IllegalArgumentException(
                    "Не указан ID сущности"
            );
        }

        if (occurredAt == null) {
            throw new IllegalArgumentException(
                    "Не указано время события"
            );
        }

        if (operation.equals("INSERT") &&
                newValues == null) {

            throw new IllegalArgumentException(
                    "Для INSERT необходимы новые значения"
            );
        }

        if (operation.equals("UPDATE") &&
                (oldValues == null ||
                        newValues == null)) {

            throw new IllegalArgumentException(
                    "Для UPDATE необходимы старые и новые значения"
            );
        }

        if (operation.equals("DELETE") &&
                oldValues == null) {

            throw new IllegalArgumentException(
                    "Для DELETE необходимы старые значения"
            );
        }
    }

    public UUID getEventId() {
        return eventId;
    }

    public void setEventId(UUID eventId) {
        this.eventId = eventId;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public Long getEntityId() {
        return entityId;
    }

    public void setEntityId(Long entityId) {
        this.entityId = entityId;
    }

    public String getOldValues() {
        return oldValues;
    }

    public void setOldValues(String oldValues) {
        this.oldValues = oldValues;
    }

    public String getNewValues() {
        return newValues;
    }

    public void setNewValues(String newValues) {
        this.newValues = newValues;
    }

    public OffsetDateTime getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(
            OffsetDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }
}