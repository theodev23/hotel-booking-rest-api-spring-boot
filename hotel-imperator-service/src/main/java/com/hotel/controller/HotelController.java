package com.hotel.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hotel.model.Offre;
import com.hotel.model.ReservationResult;
import com.hotel.service.HotelMetierService;

@RestController
@RequestMapping("/hotel")
public class HotelController {

    private final HotelMetierService service;

    public HotelController(HotelMetierService service) {
        this.service = service;
    }

    @GetMapping("/consultation")
    public ResponseEntity<List<Offre>> consulter(
            @RequestParam String ville,
            @RequestParam LocalDate dateArrivee,
            @RequestParam LocalDate dateDepart,
            @RequestParam int nbPersonnes) {

        if (ville == null
                || ville.isBlank()
                || dateArrivee == null
                || dateDepart == null
                || !dateArrivee.isBefore(dateDepart)
                || nbPersonnes <= 0) {

            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(
                service.consulter(
                        ville,
                        dateArrivee,
                        dateDepart,
                        nbPersonnes
                )
        );
    }

    @PostMapping("/reservation")
    public ResponseEntity<Void> reserver(
            @RequestParam String idOffre) {

        if (idOffre == null || idOffre.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        ReservationResult result = service.reserver(idOffre);

        return switch (result) {
            case RESERVED ->
                    ResponseEntity.ok().build();
            case ALREADY_RESERVED ->
                    ResponseEntity.status(409).build();
            case NOT_FOUND ->
                    ResponseEntity.notFound().build();
        };
    }
}
