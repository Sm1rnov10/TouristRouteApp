package com.touristrouteapp.controller;

import com.touristrouteapp.entity.Route;
import com.touristrouteapp.service.PlaceService;
import com.touristrouteapp.service.RouteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/routes")
public class RouteController {

    private final RouteService routeService;
    private final PlaceService placeService;

    public RouteController(RouteService routeService, PlaceService placeService) {
        this.routeService = routeService;
        this.placeService = placeService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Long editId,
                       @RequestParam(required = false) Long selectedRouteId,
                       Model model) {
        model.addAttribute("routes", routeService.findAll());
        model.addAttribute("route", editId == null ? new Route() : routeService.findById(editId));
        model.addAttribute("availablePlaces", placeService.findAll());

        if (selectedRouteId != null) {
            model.addAttribute("selectedRoute", routeService.findById(selectedRouteId));
            model.addAttribute("routePlaces", routeService.findRoutePlaces(selectedRouteId));
        }
        return "routes";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Route route, RedirectAttributes flash) {
        try {
            if (route.getId() == null) {
                routeService.create(route);
            } else {
                routeService.update(route.getId(), route);
            }
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/routes";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes flash) {
        try {
            routeService.delete(id);
        } catch (RuntimeException ex) {
            flash.addFlashAttribute("error", "Не удалось удалить маршрут: " + ex.getMessage());
        }
        return "redirect:/routes";
    }

    @PostMapping("/{id}/places")
    public String addPlace(@PathVariable Long id,
                           @RequestParam Long placeId,
                           @RequestParam int minutes,
                           RedirectAttributes flash) {
        try {
            routeService.addPlace(id, placeId, minutes);
        } catch (RuntimeException ex) {
            flash.addFlashAttribute("error", "Не удалось добавить место: " + ex.getMessage());
        }
        return "redirect:/routes?selectedRouteId=" + id;
    }

    @PostMapping("/{routeId}/places/{placeId}/delete")
    public String removePlace(@PathVariable Long routeId,
                              @PathVariable Long placeId,
                              RedirectAttributes flash) {
        try {
            routeService.removePlace(routeId, placeId);
        } catch (RuntimeException ex) {
            flash.addFlashAttribute("error", "Не удалось удалить место из маршрута: " + ex.getMessage());
        }
        return "redirect:/routes?selectedRouteId=" + routeId;
    }
}
