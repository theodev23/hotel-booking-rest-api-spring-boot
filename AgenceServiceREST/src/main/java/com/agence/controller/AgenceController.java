package com.agence.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.agence.model.Offre;
import com.agence.service.AgenceMetierService;

@RestController
@RequestMapping("/agence")
public class AgenceController {

    private final AgenceMetierService service;

    public AgenceController(AgenceMetierService service) {
        this.service = service;
    }

    @GetMapping("/consultation")
    public List<Offre> consulter(@RequestParam String ville,
                                 @RequestParam LocalDate dateArrivee,
                                 @RequestParam LocalDate dateDepart,
                                 @RequestParam int nbPersonnes,
                                 @RequestParam String idAgence) {

        return service.consulter(ville, dateArrivee, dateDepart, nbPersonnes, idAgence);
    }

    @PostMapping("/reservation")
    public boolean reserver(@RequestParam String idOffre) {
        return service.reserver(idOffre);
    }
}
