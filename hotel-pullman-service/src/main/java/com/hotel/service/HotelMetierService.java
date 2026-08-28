package com.hotel.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.hotel.model.Offre;
import com.hotel.model.ReservationResult;

@Service
public class HotelMetierService {

    private static final Set<String> VALID_OFFER_IDS =
            Set.of("Pullman-201", "Pullman-202");

    private final Set<String> reservedOfferIds =
            ConcurrentHashMap.newKeySet();

    private final String city;

    public HotelMetierService(
            @Value("${hotel.city}") String city) {

        this.city = city;
    }

    public List<Offre> consulter(
            String ville,
            LocalDate dateArrivee,
            LocalDate dateDepart,
            int nbPersonnes) {

        if (ville == null
                || !city.equalsIgnoreCase(ville.trim())) {
            return List.of();
        }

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

        if (isAvailable(o1, dateArrivee, dateDepart, nbPersonnes)) {
            offres.add(o1);
        }

        if (isAvailable(o2, dateArrivee, dateDepart, nbPersonnes)) {
            offres.add(o2);
        }

        return offres;
    }

    private boolean isAvailable(
            Offre offre,
            LocalDate dateArrivee,
            LocalDate dateDepart,
            int nbPersonnes) {

        return !reservedOfferIds.contains(offre.getIdOffre())
                && offre.getNbLits() >= nbPersonnes
                && !offre.getDateDebut().isAfter(dateArrivee)
                && !offre.getDateFin().isBefore(dateDepart);
    }

    public ReservationResult reserver(String idOffre) {
        if (!VALID_OFFER_IDS.contains(idOffre)) {
            return ReservationResult.NOT_FOUND;
        }

        if (!reservedOfferIds.add(idOffre)) {
            return ReservationResult.ALREADY_RESERVED;
        }

        return ReservationResult.RESERVED;
    }
}
