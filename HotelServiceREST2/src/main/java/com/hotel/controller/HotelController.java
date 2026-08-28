package com.hotel.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.hotel.model.Offre;
import com.hotel.service.HotelMetierService;

@RestController
@RequestMapping("/hotel")
public class HotelController {

    private final HotelMetierService service;

    public HotelController(HotelMetierService service) {
        this.service = service;
    }

    @GetMapping("/consultation")
    public List<Offre> consulter(
            @RequestParam String ville,
            @RequestParam LocalDate dateArrivee,
            @RequestParam LocalDate dateDepart,
            @RequestParam int nbPersonnes) {

        return service.consulter(ville, dateArrivee, dateDepart, nbPersonnes);
    }

    @PostMapping("/reservation")
    public boolean reserver(@RequestParam String idOffre) {
        return service.reserver(idOffre);
    }
}
