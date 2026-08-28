package com.hotel.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import com.hotel.model.Offre;

@Service
public class HotelMetierService {

    public List<Offre> consulter(String ville,
                                 LocalDate dateArrivee,
                                 LocalDate dateDepart,
                                 int nbPersonnes) {

        List<Offre> offres = new ArrayList<>();
        

        Offre o1 = new Offre();
        o1.setIdOffre("Pullman-201");
        o1.setHotel("Hôtel Pullman");
        o1.setPrix(90);
        o1.setNbLits(2);
        o1.setDateDebut(LocalDate.of(2030, 1, 1));
        o1.setDateFin(LocalDate.of(2030, 1, 10));
        o1.setImage("BASE64_IMAGE_PULLMAN");

        Offre o2 = new Offre();
        o2.setIdOffre("Pullman-202");
        o2.setHotel("Hôtel Pullman");
        o2.setPrix(110);
        o2.setNbLits(4);
        o2.setDateDebut(LocalDate.of(2030, 1, 1));
        o2.setDateFin(LocalDate.of(2030, 1, 10));
        o2.setImage("BASE64_IMAGE_PULLMAN");

        if (o1.getNbLits() >= nbPersonnes &&
            !o1.getDateDebut().isAfter(dateArrivee) &&
            !o1.getDateFin().isBefore(dateDepart)) {
            offres.add(o1);
        }

        if (o2.getNbLits() >= nbPersonnes &&
            !o2.getDateDebut().isAfter(dateArrivee) &&
            !o2.getDateFin().isBefore(dateDepart)) {
            offres.add(o2);
        }

        return offres;
    }

    public boolean reserver(String idOffre) {
        return "Pullman-201".equals(idOffre) ||
               "Pullman-202".equals(idOffre);
    }
}