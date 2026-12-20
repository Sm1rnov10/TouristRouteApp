package com.touristrouteapp.rest;

import com.touristrouteapp.entity.Route;
import com.touristrouteapp.entity.RoutePlace;
import com.touristrouteapp.service.RouteService;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(
        value = {"/api/routes", "/api/trip", "/trip"},
        produces = {
                MediaType.APPLICATION_JSON_VALUE,
                MediaType.APPLICATION_XML_VALUE
        }
)
public class RouteRestController {

    private final RouteService routeService;

    public RouteRestController(RouteService routeService) {
        this.routeService = routeService;
    }

    @GetMapping({"", "/"})
    public List<Route> getAllRoutes() {
        return routeService.findAll();
    }

    @GetMapping(
            value = "/xml",
            produces = MediaType.APPLICATION_XML_VALUE
    )
    public List<Route> getAllRoutesXml() {
        return getAllRoutes();
    }

    @GetMapping("/{id}")
    public Route getRouteById(@PathVariable Long id) {
        try {
            return routeService.findById(id);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Маршрут не найден"
            );
        }
    }

    @GetMapping(
            value = "/{id}/xml",
            produces = MediaType.APPLICATION_XML_VALUE
    )
    public Route getRouteByIdXml(@PathVariable Long id) {
        return getRouteById(id);
    }

    @PostMapping(
            value = {"", "/"},
            consumes = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<Route> createRoute(
            @RequestBody Route route) {

        validateRoute(route);

        if (route.getId() != null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "При создании маршрута ID указывать не нужно"
            );
        }

        Route created = routeService.create(route);

        URI location = URI.create(
                "/api/routes/" + created.getId()
        );

        return ResponseEntity
                .created(location)
                .body(created);
    }

    @PutMapping(
            value = "/{id}",
            consumes = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public Route updateRoute(
            @PathVariable Long id,
            @RequestBody Route route) {

        validateRoute(route);
        getRouteById(id);

        return routeService.update(id, route);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRoute(@PathVariable Long id) {
        getRouteById(id);
        routeService.delete(id);
    }

    @PostMapping({
            "/{id}/repeat",
            "/{id}/repeat/"
    })
    @Transactional
    public ResponseEntity<Route> repeatRoute(
            @PathVariable Long id) {

        Route original = getRouteById(id);

        List<RoutePlace> originalPlaces =
                routeService.findRoutePlaces(id);

        Route copy = new Route();

        copy.setName(original.getName() + " (копия)");
        copy.setDescription(original.getDescription());

        Route created = routeService.create(copy);

        for (RoutePlace rp : originalPlaces) {
            routeService.addPlace(
                    created.getId(),
                    rp.getPlace().getId(),
                    rp.getVisitDurationMinutes()
            );
        }

        Route result = routeService.findById(created.getId());

        return ResponseEntity
                .created(URI.create("/api/routes/" + result.getId())).body(result);
    }

    @GetMapping({
            "/{id}/places",
            "/{id}/places/"
    })
    @Transactional(readOnly = true)
    public List<RoutePlaceView> getRoutePlaces(
            @PathVariable Long id) {

        getRouteById(id);

        return routeService.findRoutePlaces(id)
                .stream()
                .map(rp -> new RoutePlaceView(
                        rp.getRoute().getId(),
                        rp.getPlace().getId(),
                        rp.getPlace().getName(),
                        rp.getVisitOrder(),
                        rp.getVisitDurationMinutes()
                ))
                .toList();
    }

    @GetMapping(
            value = "/{id}/places/xml",
            produces = MediaType.APPLICATION_XML_VALUE
    )
    @Transactional(readOnly = true)
    public List<RoutePlaceView> getRoutePlacesXml(
            @PathVariable Long id) {
        return getRoutePlaces(id);
    }

    @PostMapping(
            value = {
                    "/{id}/places",
                    "/{id}/add_place",
                    "/{id}/add_place/"
            },
            consumes = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<Route> addPlace(
            @PathVariable Long id,
            @RequestBody AddPlaceRequest request) {

        getRouteById(id);

        if (request == null ||
                request.getPlaceId() == null ||
                request.getMinutes() == null ||
                request.getMinutes() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Необходимо указать placeId и minutes > 0"
            );
        }

        try {
            routeService.addPlace(
                    id,
                    request.getPlaceId(),
                    request.getMinutes()
            );
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    e.getMessage()
            );
        }

        return ResponseEntity.ok(routeService.findById(id)
        );
    }

    @DeleteMapping("/{id}/places/{placeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removePlace(@PathVariable Long id, @PathVariable Long placeId) {
        getRouteById(id);

        boolean exists = routeService.findRoutePlaces(id)
                .stream()
                .anyMatch(rp ->
                        rp.getPlace().getId().equals(placeId)
                );

        if (!exists) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Место не найдено в данном маршруте"
            );
        }

        routeService.removePlace(id, placeId);
    }

    @DeleteMapping({
            "/{id}/remove_place",
            "/{id}/remove_place/"
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removePlaceAlternative(
            @PathVariable Long id,
            @RequestParam Long placeId) {

        removePlace(id, placeId);
    }

    private void validateRoute(Route route) {

        if (route == null ||
                route.getName() == null ||
                route.getName().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Название маршрута обязательно"
            );
        }
    }

    public static class AddPlaceRequest {

        private Long placeId;
        private Integer minutes;

        public AddPlaceRequest() {
        }

        public Long getPlaceId() {
            return placeId;
        }

        public void setPlaceId(Long placeId) {
            this.placeId = placeId;
        }

        public Integer getMinutes() {
            return minutes;
        }

        public void setMinutes(Integer minutes) {
            this.minutes = minutes;
        }
    }

    public static class RoutePlaceView {

        private Long routeId;
        private Long placeId;
        private String name;
        private int visitOrder;
        private int visitDurationMinutes;

        public RoutePlaceView() {
        }

        public RoutePlaceView(Long routeId, Long placeId, String name, int visitOrder, int visitDurationMinutes) {
            this.routeId = routeId;
            this.placeId = placeId;
            this.name = name;
            this.visitOrder = visitOrder;
            this.visitDurationMinutes = visitDurationMinutes;
        }

        public Long getRouteId() {
            return routeId;
        }

        public void setRouteId(Long routeId) {
            this.routeId = routeId;
        }

        public Long getPlaceId() {
            return placeId;
        }

        public void setPlaceId(Long placeId) {
            this.placeId = placeId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getVisitOrder() {
            return visitOrder;
        }

        public void setVisitOrder(int visitOrder) {
            this.visitOrder = visitOrder;
        }

        public int getVisitDurationMinutes() {
            return visitDurationMinutes;
        }

        public void setVisitDurationMinutes(
                int visitDurationMinutes) {
            this.visitDurationMinutes = visitDurationMinutes;
        }
    }
}