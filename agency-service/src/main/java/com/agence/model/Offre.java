package com.agence.model;

import java.math.BigDecimal;

import java.time.LocalDate;

public class Offre {

    private String idOffre;
    private BigDecimal prix;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private int nbLits;
    private String hotel;
    public Offre() {}

    public String getIdOffre() { return idOffre; }
    public void setIdOffre(String idOffre) { this.idOffre = idOffre; }

    public BigDecimal getPrix() { return prix; }
    public void setPrix(BigDecimal prix) { this.prix = prix; }

    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }

    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }

    public int getNbLits() { return nbLits; }
    public void setNbLits(int nbLits) { this.nbLits = nbLits; }

    public String getHotel() { return hotel; }
    public void setHotel(String hotel) { this.hotel = hotel; }
}
