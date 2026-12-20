package com.touristrouteapp.service;

import com.touristrouteapp.entity.Place;
import com.touristrouteapp.jms.ChangeEventPublisher;
import com.touristrouteapp.jms.EntityChangeEvent;
import com.touristrouteapp.repository.PlaceRepository;
import com.touristrouteapp.repository.RoutePlaceRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PlaceService {

    private final PlaceRepository placeRepository;
    private final RoutePlaceRepository routePlaceRepository;
    private final RouteService routeService;
    private final ChangeEventPublisher eventPublisher;
    private final ObjectMapper objectMapper;

    public PlaceService(
            PlaceRepository placeRepository,
            RoutePlaceRepository routePlaceRepository,
            RouteService routeService,
            ChangeEventPublisher eventPublisher,
            ObjectMapper objectMapper) {

        this.placeRepository = placeRepository;
        this.routePlaceRepository = routePlaceRepository;
        this.routeService = routeService;
        this.eventPublisher = eventPublisher;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public List<Place> findAll() {
        return placeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Place findById(Long id) {
        return placeRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Туристическое место не найдено: " + id)
                );
    }

    @Transactional
    public Place create(Place place) {

        if (place == null || place.getId() != null) {
            throw new IllegalArgumentException("Для создания необходимо передать место без ID");
        }

        Place created = placeRepository.saveAndFlush(place);

        EntityChangeEvent event = new EntityChangeEvent(
                "INSERT",
                "Place",
                created.getId(),
                null,
                toJson(created)
        );

        eventPublisher.publish(event);

        return created;
    }

    @Transactional
    public Place update(Long id, Place data) {

        if (data == null) {
            throw new IllegalArgumentException("Данные для обновления отсутствуют");
        }

        Place existing = findById(id);

        String oldValues = toJson(existing);

        existing.setName(data.getName());
        existing.setDescription(data.getDescription());
        existing.setAddress(data.getAddress());
        existing.setCoordinates(data.getCoordinates());
        existing.setCategory(data.getCategory());
        existing.setCost(data.getCost());

        Place updated =
                placeRepository.saveAndFlush(existing);

        String newValues = toJson(updated);

        EntityChangeEvent event = new EntityChangeEvent(
                "UPDATE",
                "Place",
                id,
                oldValues,
                newValues
        );

        eventPublisher.publish(event);

        return updated;
    }

    @Transactional
    public void delete(Long id) {

        Place existing = findById(id);

        String oldValues = toJson(existing);

        List<Long> routeIds =
                routePlaceRepository.findRouteIdsByPlaceId(id);

        for (Long routeId : routeIds) {
            routeService.removePlace(routeId, id);
        }

        placeRepository.delete(existing);
        placeRepository.flush();

        EntityChangeEvent event = new EntityChangeEvent(
                "DELETE",
                "Place",
                id,
                oldValues,
                null
        );

        eventPublisher.publish(event);
    }

    private String toJson(Place place) {

        Map<String, Object> values = new LinkedHashMap<>();

        values.put("id", place.getId());
        values.put("name", place.getName());
        values.put("description", place.getDescription());
        values.put("address", place.getAddress());
        values.put("coordinates", place.getCoordinates());
        values.put("category", place.getCategory());
        values.put("cost", place.getCost());

        try {
            return objectMapper.writeValueAsString(values);

        } catch (JacksonException e) {
            throw new IllegalStateException("Не удалось преобразовать место в JSON", e);
        }
    }
}