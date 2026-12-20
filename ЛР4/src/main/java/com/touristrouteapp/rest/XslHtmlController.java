package com.touristrouteapp.rest;

import com.touristrouteapp.entity.Place;
import com.touristrouteapp.entity.Route;
import com.touristrouteapp.entity.RoutePlace;
import com.touristrouteapp.service.PlaceService;
import com.touristrouteapp.service.RouteService;

import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;

import java.io.InputStream;
import java.io.StringWriter;
import java.util.List;

@RestController
@Transactional(readOnly = true)
public class XslHtmlController {

    private final PlaceService placeService;
    private final RouteService routeService;

    public XslHtmlController(
            PlaceService placeService,
            RouteService routeService) {

        this.placeService = placeService;
        this.routeService = routeService;
    }

    @GetMapping(
            value = "/api/places/xml",
            produces = MediaType.TEXT_HTML_VALUE
    )
    public ResponseEntity<String> getPlacesHtml() {

        Document document = createDocument();

        Element root = document.createElement("List");
        document.appendChild(root);

        List<Place> places = placeService.findAll();

        for (Place place : places) {
            addPlace(document, root, "item", place);
        }

        return transform(document, "places.xsl");
    }

    @GetMapping(
            value = "/api/places/{id}/xml",
            produces = MediaType.TEXT_HTML_VALUE
    )
    public ResponseEntity<String> getPlaceHtml(
            @PathVariable Long id) {

        Place place = findPlace(id);

        Document document = createDocument();

        addPlace(document, null, "Place", place);

        return transform(document, "places.xsl");
    }

    @GetMapping(
            value = {
                    "/api/routes/xml",
                    "/api/trip/xml",
                    "/trip/xml"
            },
            produces = MediaType.TEXT_HTML_VALUE
    )
    public ResponseEntity<String> getRoutesHtml() {

        Document document = createDocument();

        Element root = document.createElement("List");
        document.appendChild(root);

        List<Route> routes = routeService.findAll();

        for (Route route : routes) {
            addRoute(document, root, "item", route);
        }

        return transform(document, "routes.xsl");
    }

    @GetMapping(
            value = {
                    "/api/routes/{id}/xml",
                    "/api/trip/{id}/xml",
                    "/trip/{id}/xml"
            },
            produces = MediaType.TEXT_HTML_VALUE
    )
    public ResponseEntity<String> getRouteHtml(
            @PathVariable Long id) {

        Route route = findRoute(id);

        Document document = createDocument();

        addRoute(document, null, "Route", route);

        return transform(document, "routes.xsl");
    }

    @GetMapping(
            value = {
                    "/api/routes/{id}/places/xml",
                    "/api/trip/{id}/places/xml",
                    "/trip/{id}/places/xml"
            },
            produces = MediaType.TEXT_HTML_VALUE
    )
    public ResponseEntity<String> getRoutePlacesHtml(
            @PathVariable Long id) {

        findRoute(id);

        List<RoutePlace> routePlaces = routeService.findRoutePlaces(id);

        Document document = createDocument();

        Element root = document.createElement("List");
        document.appendChild(root);

        for (RoutePlace routePlace : routePlaces) {

            Element item = document.createElement("item");
            root.appendChild(item);

            addElement(
                    document,
                    item,
                    "routeId",
                    routePlace.getRoute().getId()
            );

            addElement(
                    document,
                    item,
                    "placeId",
                    routePlace.getPlace().getId()
            );

            addElement(
                    document,
                    item,
                    "name",
                    routePlace.getPlace().getName()
            );

            addElement(
                    document,
                    item,
                    "visitOrder",
                    routePlace.getVisitOrder()
            );

            addElement(
                    document,
                    item,
                    "visitDurationMinutes",
                    routePlace.getVisitDurationMinutes()
            );
        }

        return transform(
                document,
                "route-places.xsl"
        );
    }

    private Place findPlace(Long id) {
        try {
            return placeService.findById(id);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Туристическое место не найдено", ex);
        }
    }

    private Route findRoute(Long id) {
        try {
            return routeService.findById(id);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Маршрут не найден", ex);
        }
    }

    private Document createDocument() {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);

            return factory
                    .newDocumentBuilder()
                    .newDocument();

        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Ошибка создания XML-документа", ex);
        }
    }

    private void addPlace(
            Document document,
            Element parent,
            String elementName,
            Place place) {

        Element element = document.createElement(elementName);

        if (parent == null) {
            document.appendChild(element);
        } else {
            parent.appendChild(element);
        }

        addElement(
                document, element,
                "id", place.getId()
        );

        addElement(
                document, element,
                "name", place.getName()
        );

        addElement(
                document, element,
                "description", place.getDescription()
        );

        addElement(
                document, element,
                "address", place.getAddress()
        );

        addElement(
                document, element,
                "coordinates", place.getCoordinates()
        );

        addElement(
                document, element,
                "category", place.getCategory()
        );

        addElement(
                document, element,
                "cost", place.getCost()
        );
    }

    private void addRoute(
            Document document,
            Element parent,
            String elementName,
            Route route) {

        Element element = document.createElement(elementName);

        if (parent == null) {
            document.appendChild(element);
        } else {
            parent.appendChild(element);
        }

        addElement(
                document, element,
                "id", route.getId()
        );

        addElement(
                document, element,
                "name", route.getName()
        );

        addElement(
                document, element,
                "description", route.getDescription()
        );

        addElement(
                document, element,
                "durationMinutes",
                route.getDurationMinutes()
        );
    }

    private void addElement(
            Document document,
            Element parent,
            String name,
            Object value) {

        Element child = document.createElement(name);

        if (value != null) {
            child.setTextContent(String.valueOf(value));
        }

        parent.appendChild(child);
    }

    private ResponseEntity<String> transform(
            Document document,
            String stylesheetName) {

        String path = "static/xslt/" + stylesheetName;

        ClassPathResource resource = new ClassPathResource(path);

        try (InputStream xslStream = resource.getInputStream()) {

            TransformerFactory factory =TransformerFactory.newInstance();

            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);

            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");

            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");

            Transformer transformer = factory.newTransformer(new StreamSource(xslStream));

            StringWriter htmlWriter = new StringWriter();

            transformer.transform(new DOMSource(document), new StreamResult(htmlWriter));

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("text/html;charset=UTF-8")
                    )
                    .varyBy("Accept")
                    .body(htmlWriter.toString());

        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Ошибка XSLT-преобразования: " + stylesheetName, ex);
        }
    }
}