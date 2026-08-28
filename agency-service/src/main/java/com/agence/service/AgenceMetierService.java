package com.agence.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.agence.model.Offre;

@Service
public class AgenceMetierService {

    private final RestTemplate restTemplate;

    public AgenceMetierService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    private static final String HOTEL1_URL = "http://localhost:8081/hotel";
    private static final String HOTEL2_URL = "http://localhost:8082/hotel";

    public List<Offre> consulter(String ville,
                                 LocalDate dateArrivee,
                                 LocalDate dateDepart,
                                 int nbPersonnes,
                                 String idAgence) {

        List<Offre> toutesLesOffres = new ArrayList<>();

        // Appel Hôtel 1
        try {
            Offre[] h1 = restTemplate.getForObject(
                    HOTEL1_URL + "/consultation?ville={v}&dateArrivee={da}&dateDepart={dd}&nbPersonnes={nb}",
                    Offre[].class,
                    ville, dateArrivee, dateDepart, nbPersonnes
            );
            if (h1 != null) {
                toutesLesOffres.addAll(Arrays.asList(h1));
            }
        } catch (Exception e) {
            System.out.println("Hôtel 1 indisponible");
        }

        // Appel Hôtel 2
        try {
            Offre[] h2 = restTemplate.getForObject(
                    HOTEL2_URL + "/consultation?ville={v}&dateArrivee={da}&dateDepart={dd}&nbPersonnes={nb}",
                    Offre[].class,
                    ville, dateArrivee, dateDepart, nbPersonnes
            );
            if (h2 != null) {
                toutesLesOffres.addAll(Arrays.asList(h2));
            }
        } catch (Exception e) {
            System.out.println("Hôtel 2 indisponible");
        }

        //filtrage agence
        List<Offre> offresFiltrees = new ArrayList<>();
        for (Offre o : toutesLesOffres) {
            if (o.getNbLits() >= nbPersonnes
                    && !dateArrivee.isBefore(o.getDateDebut())
                    && !dateDepart.isAfter(o.getDateFin())) {

                // application de la tarification agence
                o.setPrix(appliquerTarif(idAgence, o.getPrix()));
                offresFiltrees.add(o);
            }
        }

        return offresFiltrees;
    }

    private double appliquerTarif(String idAgence, double prix) {
        if ("AG001".equals(idAgence)) {
            return prix * 0.9; // remise de 10 %
        }
        return prix;
    }

    public boolean reserver(String idOffre) {

        // Tentative réservation Hôtel 1
        try {
            Boolean ok = restTemplate.postForObject(
                    HOTEL1_URL + "/reservation?idOffre={id}",
                    null,
                    Boolean.class,
                    idOffre
            );
            if (Boolean.TRUE.equals(ok)) {
                return true;
            }
        } catch (Exception ignored) {}

        // Tentative réservation Hôtel 2
        try {
            Boolean ok = restTemplate.postForObject(
                    HOTEL2_URL + "/reservation?idOffre={id}",
                    null,
                    Boolean.class,
                    idOffre
            );
            return Boolean.TRUE.equals(ok);
        } catch (Exception e) {
            return false;
        }
    }
}