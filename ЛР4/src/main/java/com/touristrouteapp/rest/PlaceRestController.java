package com.touristrouteapp.rest;

import com.touristrouteapp.entity.Place;
import com.touristrouteapp.service.PlaceService;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping(
        value = "/api/places",
        produces = {
                MediaType.APPLICATION_JSON_VALUE,
                MediaType.APPLICATION_XML_VALUE
        }
)
public class PlaceRestController {

    private final PlaceService placeService;

    public PlaceRestController(PlaceService placeService) {
        this.placeService = placeService;
    }

    @GetMapping({"", "/"})
    public List<Place> getAllPlaces() {
        return placeService.findAll();
    }

    @GetMapping(
            value = "/xml",
            produces = MediaType.APPLICATION_XML_VALUE
    )
    public List<Place> getAllPlacesXml() {
        return placeService.findAll();
    }

    @GetMapping({"/filter", "/filter/"})
    public List<Place> filterPlaces(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Double minCost,
            @RequestParam(required = false) Double maxCost) {

        if (minCost != null && maxCost != null
                && minCost > maxCost) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Минимальная стоимость больше максимальной"
            );
        }

        return placeService.findAll().stream()
                .filter(p -> contains(p.getName(), name))
                .filter(p -> contains(p.getCategory(), category))
                .filter(p -> contains(p.getAddress(), city))
                .filter(p -> minCost == null ||
                        p.getCost() >= minCost)
                .filter(p -> maxCost == null ||
                        p.getCost() <= maxCost)
                .toList();
    }

    @GetMapping("/{id}")
    public Place getPlaceById(@PathVariable Long id) {
        try {
            return placeService.findById(id);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Туристическое место не найдено"
            );
        }
    }

    @GetMapping(
            value = "/{id}/xml",
            produces = MediaType.APPLICATION_XML_VALUE
    )
    public Place getPlaceByIdXml(@PathVariable Long id) {
        return getPlaceById(id);
    }

    @PostMapping(
            value = {"", "/"},
            consumes = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<Place> createPlace(
            @RequestBody Place place) {

        validatePlace(place);

        try {
            Place created = placeService.create(place);

            URI location = URI.create(
                    "/api/places/" + created.getId()
            );

            return ResponseEntity
                    .created(location)
                    .body(created);

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    e.getMessage()
            );
        }
    }

    @PutMapping(
            value = "/{id}",
            consumes = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public Place updatePlace(
            @PathVariable Long id,
            @RequestBody Place place) {

        validatePlace(place);

        try {
            return placeService.update(id, place);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Туристическое место не найдено"
            );
        }
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePlace(@PathVariable Long id) {
        getPlaceById(id);
        placeService.delete(id);
    }

    private boolean contains(String value, String search) {
        if (search == null || search.isBlank()) {
            return true;
        }

        return value != null &&
                value.toLowerCase(Locale.ROOT)
                        .contains(search.trim()
                                .toLowerCase(Locale.ROOT));
    }

    private void validatePlace(Place place) {
        if (place == null ||
                place.getName() == null ||
                place.getName().isBlank() ||
                place.getAddress() == null ||
                place.getAddress().isBlank() ||
                place.getCategory() == null ||
                place.getCategory().isBlank() ||
                !Double.isFinite(place.getCost()) ||
                place.getCost() < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Некорректные данные туристического места"
            );
        }
    }
}