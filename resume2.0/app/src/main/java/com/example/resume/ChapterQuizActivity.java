package com.example.resume;


import android.os.Bundle;
import android.widget.TextView;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class ChapterQuizActivity extends AppCompatActivity {

    private TextView txtCourseTitleQuiz, txtChapterTitleQuiz, txtQuizResult;
    private RecyclerView recyclerQuiz;
    private MaterialButton btnValidateQuiz, btnResetQuiz, btnShareQuiz;
    private QuizQuestionAdapter adapter;

    private int quizId = -1;
    private List<Question> questions;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chapter_quiz);

        // Toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbarQuiz);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Binder les vues
        txtCourseTitleQuiz = findViewById(R.id.txtCourseTitleQuiz);
        txtChapterTitleQuiz = findViewById(R.id.txtChapterTitleQuiz);
        txtQuizResult = findViewById(R.id.txtQuizResult);
        recyclerQuiz = findViewById(R.id.recyclerQuiz);
        btnValidateQuiz = findViewById(R.id.btnValidateQuiz);
        btnResetQuiz = findViewById(R.id.btnResetQuiz);
        btnShareQuiz = findViewById(R.id.btnShareQuiz);

        // Récupérer les extras
        String courseTitle = getIntent().getStringExtra("courseTitle");
        String chapterTitle = getIntent().getStringExtra("chapterTitle");
        String quizTitle = getIntent().getStringExtra("quizTitle"); // optionnel
        String quizJson = getIntent().getStringExtra("quizJson");
        quizId = getIntent().getIntExtra("quizId", -1);

        if (courseTitle == null) courseTitle = "Cours";
        if (chapterTitle == null) chapterTitle = "Chapitre";

        txtCourseTitleQuiz.setText(courseTitle);
        txtChapterTitleQuiz.setText(chapterTitle);

        // Convertir le JSON en liste de Question
        Type listType = new TypeToken<List<Question>>() {}.getType();
        questions = new Gson().fromJson(quizJson, listType);

        // Configurer la RecyclerView
        recyclerQuiz.setLayoutManager(new LinearLayoutManager(this));
        adapter = new QuizQuestionAdapter(this, questions);
        recyclerQuiz.setAdapter(adapter);

        // Message initial sous le quiz
        txtQuizResult.setText("Répondez aux questions puis appuyez sur « Valider ».");

        // Bouton Valider (soumission à implémenter plus tard)
        btnValidateQuiz.setOnClickListener(v -> {

            if (quizId == -1) {
                txtQuizResult.setText("Erreur : quizId invalide.");
                return;
            }

            // 1. Récupérer réponses dans l’adapter
            Map<String, List<Integer>> answers = adapter.getUserAnswers();

            QuizSubmitRequest req = new QuizSubmitRequest(answers);

            ApiService api = ApiClient.getApiService(this);

            btnValidateQuiz.setEnabled(false);
            btnValidateQuiz.setText("Validation...");

            api.submitQuiz(quizId, req).enqueue(new Callback<QuizSubmitResponse>() {
                @Override
                public void onResponse(Call<QuizSubmitResponse> call, Response<QuizSubmitResponse> response) {

                    btnValidateQuiz.setEnabled(true);
                    btnValidateQuiz.setText("Valider");

                    if (!response.isSuccessful() || response.body() == null) {
                        txtQuizResult.setText("Erreur : " + response.code());
                        return;
                    }

                    QuizSubmitResponse r = response.body();

                    txtQuizResult.setText(
                            "Score : " + r.getScore() + "%\n" +
                                    "Correct : " + r.getCorrect() + "/" + r.getTotal()
                    );

                    // Construire la map idQuestion -> détail
                    Map<String, QuizSubmitResponse.Detail> map = new HashMap<>();
                    if (r.getDetails() != null) {
                        for (QuizSubmitResponse.Detail d : r.getDetails()) {
                            map.put(d.getId(), d);
                        }
                    }

                    // Demander à l'adapter d'afficher Bonne/Mauvaise réponse sous chaque question
                    adapter.applyCorrections(map);
                }


                @Override
                public void onFailure(Call<QuizSubmitResponse> call, Throwable t) {
                    btnValidateQuiz.setEnabled(true);
                    btnValidateQuiz.setText("Valider");
                    txtQuizResult.setText("Erreur réseau : " + t.getMessage());
                }
            });
        });


        // Bouton Réinitialiser : réinitialise les réponses sélectionnées
        btnResetQuiz.setOnClickListener(v -> {
            adapter.resetAnswers();
            txtQuizResult.setText("Réponses réinitialisées.");
        });

        // Bouton Partager : à implémenter plus tard
        btnShareQuiz.setOnClickListener(v -> {
            txtQuizResult.setText("Partage du quiz à implémenter.");
        });
    }
}
