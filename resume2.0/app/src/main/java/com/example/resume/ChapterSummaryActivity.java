package com.example.resume;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;

import io.noties.markwon.Markwon;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChapterSummaryActivity extends AppCompatActivity {

    // Clés d'intent unifiées avec l'adapter
    public static final String EXTRA_CHAPTER_ID = "EXTRA_CHAPTER_ID";
    public static final String EXTRA_CHAPTER_TITLE = "EXTRA_CHAPTER_TITLE";
    public static final String EXTRA_COURSE_TITLE = "EXTRA_COURSE_TITLE";

    private TextView txtCourseTitle, txtChapterTitle, txtSummaryContent;
    private MaterialButton btnCopy, btnDownload, btnQuiz, btnShare;

    private int chapterId = -1;

    // Instance Markwon pour rendre le Markdown
    private Markwon markwon;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chapter_summary);

        MaterialToolbar toolbar = findViewById(R.id.toolbarSummary);
        toolbar.setNavigationOnClickListener(v -> finish());

        txtCourseTitle = findViewById(R.id.txtCourseTitleSummary);
        txtChapterTitle = findViewById(R.id.txtChapterTitleSummary);
        txtSummaryContent = findViewById(R.id.txtSummaryContent);

        btnCopy = findViewById(R.id.btnCopy);
        btnDownload = findViewById(R.id.btnDownload);
        btnQuiz = findViewById(R.id.btnGenerateQuiz);
        btnShare = findViewById(R.id.btnShareSummary);

        // Initialise Markwon une seule fois
        markwon = Markwon.create(this);

        // Récupération des données envoyées par l'écran des chapitres
        chapterId = getIntent().getIntExtra(EXTRA_CHAPTER_ID, -1);
        String courseTitle = getIntent().getStringExtra(EXTRA_COURSE_TITLE);
        String chapterTitle = getIntent().getStringExtra(EXTRA_CHAPTER_TITLE);

        if (courseTitle == null) courseTitle = "Cours";
        if (chapterTitle == null) chapterTitle = "Chapitre";

        txtCourseTitle.setText(courseTitle);
        txtChapterTitle.setText(chapterTitle);

        if (chapterId == -1) {
            txtSummaryContent.setText("Erreur : identifiant de chapitre invalide.");
            Toast.makeText(this, "Chapitre invalide", Toast.LENGTH_LONG).show();
            btnQuiz.setEnabled(false);
        } else {
            // Charger ou générer le résumé depuis l'API
            loadSummaryFromApi();
        }

        // Bouton Copier
        btnCopy.setOnClickListener(v -> {
            ClipboardManager clipboard =
                    (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Résumé", txtSummaryContent.getText().toString());
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Résumé copié dans le presse-papiers", Toast.LENGTH_SHORT).show();
        });

        // Bouton Télécharger (.md / .pdf plus tard)
        btnDownload.setOnClickListener(v ->
                Toast.makeText(this, "Téléchargement du résumé (à implémenter)", Toast.LENGTH_SHORT).show());

        // Bouton Générer le quiz
        btnQuiz.setOnClickListener(v -> {
            btnQuiz.setEnabled(false);
            btnQuiz.setText("Chargement...");

            ApiService api = ApiClient.getApiService(this);

            api.getChapterQuiz(chapterId).enqueue(new Callback<QuizResponse>() {
                @Override
                public void onResponse(Call<QuizResponse> call, Response<QuizResponse> response) {
                    btnQuiz.setEnabled(true);
                    btnQuiz.setText("Générer le quiz");

                    if (!response.isSuccessful() || response.body() == null) {
                        Toast.makeText(ChapterSummaryActivity.this,
                                "Erreur quiz : " + response.code(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    QuizResponse quiz = response.body();

                    Intent intent = new Intent(ChapterSummaryActivity.this, ChapterQuizActivity.class);
                    intent.putExtra("quizId", quiz.getQuizId());
                    intent.putExtra("courseTitle", txtCourseTitle.getText().toString());
                    intent.putExtra("chapterTitle", txtChapterTitle.getText().toString());
                    intent.putExtra("quizTitle", quiz.getQuiz().getTitle());

                    // On convertit en JSON pour passer la liste
                    intent.putExtra("quizJson", new Gson().toJson(quiz.getQuiz().getQuestions()));

                    startActivity(intent);
                }

                @Override
                public void onFailure(Call<QuizResponse> call, Throwable t) {
                    btnQuiz.setEnabled(true);
                    btnQuiz.setText("Générer le quiz");

                    Toast.makeText(ChapterSummaryActivity.this,
                            "Erreur réseau : " + t.getMessage(),
                            Toast.LENGTH_LONG).show();
                }
            });
        });


        // Bouton Partager
        btnShare.setOnClickListener(v ->
                Toast.makeText(this, "Partager le résumé (à implémenter)", Toast.LENGTH_SHORT).show());
    }

    // --------------------------------------------------------------------
    // Appel API : GET /api/chapters/{id}/resume
    // --------------------------------------------------------------------
    private void loadSummaryFromApi() {
        // Texte d’attente simple
        txtSummaryContent.setText("Génération du résumé en cours...\n\n"
                + "Cette étape peut prendre quelques secondes car l'IA lit le PDF stocké sur Supabase.");

        btnQuiz.setEnabled(false);

        ApiService api = ApiClient.getApiService(this);
        api.getChapterResume(chapterId).enqueue(new Callback<ResumeDto>() {
            @Override
            public void onResponse(Call<ResumeDto> call, Response<ResumeDto> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    String backendMessage = "";
                    try {
                        if (response.errorBody() != null) {
                            backendMessage = response.errorBody().string();
                        }
                    } catch (Exception e) {
                        backendMessage = "Erreur lecture message : " + e.getMessage();
                    }

                    txtSummaryContent.setText("Erreur lors de la récupération du résumé :\n"
                            + backendMessage);
                    Toast.makeText(ChapterSummaryActivity.this,
                            "Erreur résumé (" + response.code() + ")",
                            Toast.LENGTH_LONG).show();
                    return;
                }

                String summary = response.body().getResume();
                if (summary == null || summary.trim().isEmpty()) {
                    txtSummaryContent.setText("Résumé vide ou indisponible pour ce chapitre.");
                    btnQuiz.setEnabled(false);
                } else {
                    // 👉 Ici on rend le Markdown : titres, sous-titres, listes, gras...
                    markwon.setMarkdown(txtSummaryContent, summary);
                    btnQuiz.setEnabled(true);
                }
            }

            @Override
            public void onFailure(Call<ResumeDto> call, Throwable t) {
                txtSummaryContent.setText("Erreur réseau lors de la récupération du résumé :\n"
                        + t.getMessage());
                Toast.makeText(ChapterSummaryActivity.this,
                        "Erreur réseau : " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
