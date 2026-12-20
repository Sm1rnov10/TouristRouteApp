package com.touristrouteapp.controller;

import com.touristrouteapp.entity.Place;
import com.touristrouteapp.service.PlaceService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/places")
public class PlaceController {

    private final PlaceService placeService;

    public PlaceController(PlaceService placeService) {
        this.placeService = placeService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Long editId, Model model) {
        model.addAttribute("places", placeService.findAll());
        model.addAttribute("place", editId == null ? new Place() : placeService.findById(editId));
        return "places";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Place place, RedirectAttributes flash) {
        try {
            if (place.getId() == null) {
                placeService.create(place);
            } else {
                placeService.update(place.getId(), place);
            }
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/places";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes flash) {
        try {
            placeService.delete(id);
        } catch (RuntimeException ex) {
            flash.addFlashAttribute("error", "Не удалось удалить место: " + ex.getMessage());
        }
        return "redirect:/places";
    }
}
