package com.touristrouteapp.service;

import com.touristrouteapp.entity.Place;
import com.touristrouteapp.entity.Route;
import com.touristrouteapp.entity.RoutePlace;
import com.touristrouteapp.entity.RoutePlaceId;

import com.touristrouteapp.jms.ChangeEventPublisher;
import com.touristrouteapp.jms.EntityChangeEvent;

import com.touristrouteapp.repository.PlaceRepository;
import com.touristrouteapp.repository.RouteRepository;
import com.touristrouteapp.repository.RoutePlaceRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class RouteService {

    private final RouteRepository routeRepository;
    private final PlaceRepository placeRepository;
    private final RoutePlaceRepository routePlaceRepository;

    private final ChangeEventPublisher eventPublisher;
    private final ObjectMapper objectMapper;

    public RouteService(
            RouteRepository routeRepository,
            PlaceRepository placeRepository,
            RoutePlaceRepository routePlaceRepository,
            ChangeEventPublisher eventPublisher,
            ObjectMapper objectMapper) {

        this.routeRepository = routeRepository;
        this.placeRepository = placeRepository;
        this.routePlaceRepository = routePlaceRepository;
        this.eventPublisher = eventPublisher;
        this.objectMapper = objectMapper;
    }

    public List<Route> findAll() {
        return routeRepository.findAll();
    }

    public Route findById(Long id) {
        return routeRepository.findById(id).orElseThrow(() ->
                        new IllegalArgumentException(
                                "Маршрут не найден: " + id
                        )
                );
    }

    @Transactional
    public Route create(Route route) {

        if (route == null || route.getId() != null) {
            throw new IllegalArgumentException("Новый маршрут должен быть без ID");
        }

        route.setDurationMinutes(0);

        Route created = routeRepository.saveAndFlush(route);

        EntityChangeEvent event = new EntityChangeEvent(
                "INSERT",
                "Route",
                created.getId(),
                null,
                toJson(created)
        );

        eventPublisher.publish(event);

        return created;
    }

    @Transactional
    public Route update(Long id, Route updatedRoute) {

        if (updatedRoute == null) {
            throw new IllegalArgumentException("Данные маршрута отсутствуют");
        }

        Route existing = findById(id);

        String oldValues = toJson(existing);

        boolean changed = !Objects.equals(
                        existing.getName(),
                        updatedRoute.getName()
                )
                        ||
                        !Objects.equals(
                                existing.getDescription(),
                                updatedRoute.getDescription()
                        );

        existing.setName(updatedRoute.getName());
        existing.setDescription(updatedRoute.getDescription());

        if (changed) {
            Route saved =
                    routeRepository.saveAndFlush(existing);

            EntityChangeEvent event = new EntityChangeEvent(
                            "UPDATE",
                            "Route",
                            id,
                            oldValues,
                            toJson(saved)
                    );

            eventPublisher.publish(event);
        }

        return existing;
    }

    @Transactional
    public void delete(Long id) {

        Route route = routeRepository.findById(id).orElse(null);

        if (route == null) {
            return;
        }

        String oldRouteValues = toJson(route);

        List<RoutePlace> places = routePlaceRepository.findByRoute_IdOrderByVisitOrderAsc(id);

        for (RoutePlace routePlace : places) {

            String oldPlaceValues =
                    toJson(routePlace);

            EntityChangeEvent event = new EntityChangeEvent(
                            "DELETE",
                            "RoutePlace",
                            id,
                            oldPlaceValues,
                            null
                    );

            eventPublisher.publish(event);
        }

        routePlaceRepository.deleteAll(places);
        routePlaceRepository.flush();

        routeRepository.delete(route);
        routeRepository.flush();

        EntityChangeEvent event = new EntityChangeEvent(
                        "DELETE",
                        "Route",
                        id,
                        oldRouteValues,
                        null
                );

        eventPublisher.publish(event);
    }

    public List<RoutePlace> findRoutePlaces(Long routeId) {

        return routePlaceRepository.findByRoute_IdOrderByVisitOrderAsc(routeId);
    }

    @Transactional
    public void addPlace(
            Long routeId,
            Long placeId,
            int minutes) {

        if (minutes <= 0) {
            throw new IllegalArgumentException("Продолжительность должна быть положительной");
        }

        Route route = findById(routeId);

        Place place = placeRepository.findById(placeId).orElseThrow(() ->
                        new IllegalArgumentException(
                                "Место не найдено"
                        )
                );

        RoutePlaceId id = new RoutePlaceId(routeId, placeId);

        if (routePlaceRepository.existsById(id)) {
            throw new IllegalArgumentException(
                    "Место уже добавлено в маршрут"
            );
        }

        List<RoutePlace> places = findRoutePlaces(routeId);

        int nextOrder = places.stream()
                .mapToInt(RoutePlace::getVisitOrder)
                .max()
                .orElse(0) + 1;

        RoutePlace routePlace = new RoutePlace(
                route,
                place,
                nextOrder,
                minutes
        );

        RoutePlace created = routePlaceRepository.saveAndFlush(routePlace);

        EntityChangeEvent event = new EntityChangeEvent(
                        "INSERT",
                        "RoutePlace",
                        routeId,
                        null,
                        toJson(created)
                );

        eventPublisher.publish(event);

        recalculateDuration(routeId);
    }

    @Transactional
    public void removePlace(
            Long routeId,
            Long placeId) {

        RoutePlaceId id =
                new RoutePlaceId(routeId, placeId);

        RoutePlace routePlace = routePlaceRepository.findById(id).orElse(null);

        if (routePlace == null) {
            return;
        }

        String oldValues = toJson(routePlace);

        int removedOrder =
                routePlace.getVisitOrder();

        routePlaceRepository.delete(routePlace);
        routePlaceRepository.flush();

        EntityChangeEvent deleteEvent = new EntityChangeEvent(
                        "DELETE",
                        "RoutePlace",
                        routeId,
                        oldValues,
                        null
                );

        eventPublisher.publish(deleteEvent);

        List<RoutePlace> remaining = findRoutePlaces(routeId);

        for (RoutePlace rp : remaining) {

            if (rp.getVisitOrder() > removedOrder) {

                String oldOrderValues = toJson(rp);

                rp.setVisitOrder(
                        rp.getVisitOrder() - 1
                );

                RoutePlace updated =
                        routePlaceRepository.saveAndFlush(rp);

                EntityChangeEvent updateEvent = new EntityChangeEvent(
                                "UPDATE",
                                "RoutePlace",
                                routeId,
                                oldOrderValues,
                                toJson(updated)
                        );

                eventPublisher.publish(updateEvent);
            }
        }

        recalculateDuration(routeId);
    }

    private void recalculateDuration(Long routeId) {

        Route route = findById(routeId);

        List<RoutePlace> places =
                findRoutePlaces(routeId);

        long totalMinutes = places.stream()
                .mapToLong(
                        RoutePlace::getVisitDurationMinutes
                )
                .sum();

        int newDuration = Math.toIntExact(totalMinutes);

        int oldDuration = route.getDurationMinutes();

        if (oldDuration == newDuration) {
            return;
        }

        String oldValues = toJson(route);

        route.setDurationMinutes(newDuration);

        Route updated = routeRepository.saveAndFlush(route);

        EntityChangeEvent event =
                new EntityChangeEvent(
                        "UPDATE",
                        "Route",
                        routeId,
                        oldValues,
                        toJson(updated)
                );

        eventPublisher.publish(event);
    }

    private String toJson(Route route) {

        Map<String, Object> values =
                new LinkedHashMap<>();

        values.put("id", route.getId());
        values.put("name", route.getName());
        values.put(
                "description",
                route.getDescription()
        );
        values.put(
                "durationMinutes",
                route.getDurationMinutes()
        );

        return serialize(values);
    }

    private String toJson(RoutePlace routePlace) {

        Map<String, Object> values =
                new LinkedHashMap<>();

        values.put(
                "routeId",
                routePlace.getRoute().getId()
        );

        values.put(
                "placeId",
                routePlace.getPlace().getId()
        );

        values.put(
                "placeName",
                routePlace.getPlace().getName()
        );

        values.put(
                "visitOrder",
                routePlace.getVisitOrder()
        );

        values.put(
                "visitDurationMinutes",
                routePlace.getVisitDurationMinutes()
        );

        return serialize(values);
    }

    private String serialize(
            Map<String, Object> values) {

        try {
            return objectMapper.writeValueAsString(values);

        } catch (JacksonException e) {
            throw new IllegalStateException("Не удалось преобразовать данные в JSON", e);
        }
    }
}