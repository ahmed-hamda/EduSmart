package com.example.resume;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class SharesFragment extends Fragment {

    private RecyclerView recyclerShares;

    public SharesFragment() {
        // Required empty constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_shares, container, false);

        recyclerShares = root.findViewById(R.id.recyclerShares);
        recyclerShares.setLayoutManager(new LinearLayoutManager(getContext()));

        // 🔹 Données factices pour tester (comme SAKAI)
        List<ShareItem> shares = new ArrayList<>();
        shares.add(new ShareItem(
                "Résumé Scrum – Chapitre 1",
                "Prof. Sana",
                "24/11/2025",
                "Résumé",
                "Méthode Agile"));
        shares.add(new ShareItem(
                "Quiz Scrum – Chapitre 2",
                "Prof. Sana",
                "25/11/2025",
                "Quiz",
                "Méthode Agile"));
        shares.add(new ShareItem(
                "Chapitre 3 – Scrum avancé",
                "Prof. Sana",
                "26/11/2025",
                "Chapitre",
                "Méthode Agile"));
        shares.add(new ShareItem(
                "Résumé TCP/IP – Chapitre 1",
                "Prof. Réseau",
                "23/11/2025",
                "Résumé",
                "Réseaux informatiques"));

        ShareAdapter adapter = new ShareAdapter(requireContext(), shares);
        recyclerShares.setAdapter(adapter);

        return root;
    }
}
