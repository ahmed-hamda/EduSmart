package com.example.resume;

import java.util.List;

public class Chapter {

    // Champs mappés sur le JSON du backend
    private int id;
    private String titre;
    private String description;
    private List<DocumentDto> documents;

    // --- Getters utilisés par Retrofit / Gson ---

    public int getId() {
        return id;
    }

    // le backend envoie "titre" → on expose un getter "title" pour l'UI
    public String getTitle() {
        return titre != null ? titre : "";
    }

    public String getDescription() {
        return description != null ? description : "";
    }

    public List<DocumentDto> getDocuments() {
        return documents;
    }

    /**
     * Petit helper pour afficher le nom du 1er fichier
     * dans la carte de chapitre (peut-être vide).
     */
    public String getFileName() {
        if (documents != null && !documents.isEmpty()) {
            DocumentDto d = documents.get(0);
            if (d != null && d.getFilename() != null) {
                return d.getFilename();
            }
        }
        return "";
    }
}
