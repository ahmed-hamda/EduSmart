package com.example.resume;

import com.example.resume.R;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class CourseIconMapper {

    private static final Map<String, Integer> ICONS = new HashMap<>();

    static {
        // 📚 Mapping exact des catégories backend → images drawable/

        ICONS.put("anglais", R.drawable.anglais);
        ICONS.put("art", R.drawable.art);
        ICONS.put("autre", R.drawable.autre);

        ICONS.put("biologie", R.drawable.biologie);
        ICONS.put("chimie", R.drawable.chemie);

        ICONS.put("data science", R.drawable.datascience);
        ICONS.put("programmation", R.drawable.programmation);
        ICONS.put("informatique", R.drawable.informatique);
        ICONS.put("réseaux", R.drawable.reseaux);

        ICONS.put("droit", R.drawable.droit);
        ICONS.put("finance", R.drawable.finance);

        ICONS.put("français", R.drawable.francais);
        ICONS.put("mathématiques", R.drawable.mathematiques);

        ICONS.put("medecine", R.drawable.medcine);
        ICONS.put("pharmacie", R.drawable.pharmcie);
        ICONS.put("physique", R.drawable.physique);

        ICONS.put("marketing", R.drawable.marketing);
    }

    // ---------------------------------------------------------
    // 🔍 Fonction principale : retourne l'image liée à la catégorie
    // ---------------------------------------------------------
    public static int getIcon(String categoryName) {
        if (categoryName == null || categoryName.trim().isEmpty()) {
            return R.drawable.ic_course_placeholder;
        }

        String key = categoryName.trim().toLowerCase(Locale.ROOT);

        if (ICONS.containsKey(key)) {
            return ICONS.get(key);
        }

        // Image par défaut si catégorie inconnue
        return R.drawable.ic_course_placeholder;
    }
}
