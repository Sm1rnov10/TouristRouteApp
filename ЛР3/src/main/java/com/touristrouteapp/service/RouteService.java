package com.touristrouteapp.service;

import com.touristrouteapp.entity.Place;
import com.touristrouteapp.entity.Route;
import com.touristrouteapp.entity.RoutePlace;
import com.touristrouteapp.entity.RoutePlaceId;

import com.touristrouteapp.repository.PlaceRepository;
import com.touristrouteapp.repository.RouteRepository;
import com.touristrouteapp.repository.RoutePlaceRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class RouteService {

    private final RouteRepository routeRepository;
    private final PlaceRepository placeRepository;
    private final RoutePlaceRepository routePlaceRepository;

    public RouteService(RouteRepository routeRepository,
                        PlaceRepository placeRepository,
                        RoutePlaceRepository routePlaceRepository) {
        this.routeRepository = routeRepository;
        this.placeRepository = placeRepository;
        this.routePlaceRepository = routePlaceRepository;
    }

    public List<Route> findAll() {
        return routeRepository.findAll();
    }

    public Route findById(Long id) {
        return routeRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Маршрут не найден"));
    }

    @Transactional
    public Route create(Route route) {
        if (route.getId() != null) {
            throw new IllegalArgumentException(
                    "У нового маршрута не должен быть указан ID");
        }

        route.setDurationMinutes(0);
        return routeRepository.save(route);
    }

    @Transactional
    public Route update(Long id, Route updatedRoute) {
        Route existing = findById(id);

        existing.setName(updatedRoute.getName());
        existing.setDescription(updatedRoute.getDescription());

        return existing;
    }

    @Transactional
    public void delete(Long id) {
        Route route = routeRepository.findById(id).orElse(null);

        if (route == null) {
            return;
        }

        List<RoutePlace> places =
                routePlaceRepository.findByRoute_IdOrderByVisitOrderAsc(id);

        routePlaceRepository.deleteAll(places);
        routePlaceRepository.flush();

        routeRepository.delete(route);
    }

    public List<RoutePlace> findRoutePlaces(Long routeId) {
        return routePlaceRepository
                .findByRoute_IdOrderByVisitOrderAsc(routeId);
    }

    @Transactional
    public void addPlace(Long routeId, Long placeId, int minutes) {
        if (minutes <= 0) {
            throw new IllegalArgumentException(
                    "Продолжительность должна быть положительной");
        }

        Route route = findById(routeId);

        Place place = placeRepository.findById(placeId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Место не найдено"));

        RoutePlaceId id = new RoutePlaceId(routeId, placeId);

        if (routePlaceRepository.existsById(id)) {
            throw new IllegalArgumentException(
                    "Место уже добавлено в маршрут");
        }

        List<RoutePlace> places = findRoutePlaces(routeId);

        int nextOrder = places.stream()
                .mapToInt(RoutePlace::getVisitOrder)
                .max()
                .orElse(0) + 1;

        RoutePlace routePlace =
                new RoutePlace(route, place, nextOrder, minutes);

        routePlaceRepository.saveAndFlush(routePlace);

        recalculateDuration(routeId);
    }

    @Transactional
    public void removePlace(Long routeId, Long placeId) {
        RoutePlaceId id = new RoutePlaceId(routeId, placeId);

        RoutePlace routePlace =
                routePlaceRepository.findById(id).orElse(null);

        if (routePlace == null) {
            return;
        }

        int removedOrder = routePlace.getVisitOrder();

        routePlaceRepository.delete(routePlace);
        routePlaceRepository.flush();

        List<RoutePlace> remaining = findRoutePlaces(routeId);

        for (RoutePlace rp : remaining) {
            if (rp.getVisitOrder() > removedOrder) {
                rp.setVisitOrder(rp.getVisitOrder() - 1);
                routePlaceRepository.saveAndFlush(rp);
            }
        }

        recalculateDuration(routeId);
    }

    private void recalculateDuration(Long routeId) {
        Route route = findById(routeId);

        List<RoutePlace> places = findRoutePlaces(routeId);

        long totalMinutes = places.stream()
                .mapToLong(RoutePlace::getVisitDurationMinutes)
                .sum();

        route.setDurationMinutes(Math.toIntExact(totalMinutes));
    }
}
