package com.teambridge.teambridge_backend.entity;

public enum NiveauCompetence {
    DEBUTANT(1),
    INTERMEDIAIRE(2),
    CONFIRME(3),
    EXPERT(4);

    private final int niveau;

    NiveauCompetence(int niveau) {
        this.niveau = niveau;
    }

    public int getNiveau() {
        return niveau;
    }
}