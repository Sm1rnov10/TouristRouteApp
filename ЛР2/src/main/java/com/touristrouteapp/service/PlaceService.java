package com.touristrouteapp.service;

import com.touristrouteapp.entity.Place;
import com.touristrouteapp.repository.PlaceRepository;
import com.touristrouteapp.repository.RoutePlaceRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PlaceService {

    private final PlaceRepository placeRepository;
    private final RoutePlaceRepository routePlaceRepository;
    private final RouteService routeService;

    public PlaceService(PlaceRepository placeRepository, RoutePlaceRepository routePlaceRepository, RouteService routeService) {
        this.placeRepository = placeRepository;
        this.routePlaceRepository = routePlaceRepository;
        this.routeService = routeService;
    }

    public List<Place> findAll() {
        return placeRepository.findAll();
    }

    public Place findById(Long id) {
        return placeRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Место не найдено"));
    }

    @Transactional
    public Place create(Place place) {
        if (place.getId() != null) {
            throw new IllegalArgumentException(
                    "У нового места не должен быть указан ID");
        }

        return placeRepository.save(place);
    }

    @Transactional
    public Place update(Long id, Place updatedPlace) {
        Place existing = findById(id);

        existing.setName(updatedPlace.getName());
        existing.setDescription(updatedPlace.getDescription());
        existing.setAddress(updatedPlace.getAddress());
        existing.setCoordinates(updatedPlace.getCoordinates());
        existing.setCategory(updatedPlace.getCategory());
        existing.setCost(updatedPlace.getCost());

        return existing;
    }

    @Transactional
    public void delete(Long id) {
        Place place = findById(id);

        List<Long> routeIds =
                routePlaceRepository.findRouteIdsByPlaceId(id);

        for (Long routeId : routeIds) {
            routeService.removePlace(routeId, id);
        }

        placeRepository.delete(place);
    }
}
