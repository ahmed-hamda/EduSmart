package com.example.resume;

import android.os.Bundle;
import android.widget.Toast;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChaptersActivity extends AppCompatActivity {

    public static final String EXTRA_COURSE_ID = "EXTRA_COURSE_ID";
    public static final String EXTRA_COURSE_TITLE = "EXTRA_COURSE_TITLE";
    public static final String EXTRA_COURSE_CATEGORY = "EXTRA_COURSE_CATEGORY";

    private int courseId = -1;
    private String courseTitle = "";
    private String courseCategory = "";

    // UI
    private MaterialToolbar toolbar;
    private TextView txtCourseTitle;
    private TextView txtCourseCategory;
    private TextInputEditText edtChapterTitle;
    private TextInputEditText edtChapterDescription;
    private MaterialButton btnChooseFile;
    private MaterialButton btnAddChapter;
    private RecyclerView recyclerChapters;

    // Données
    private final List<Chapter> chapterList = new ArrayList<>();
    private ChapterAdapter chapterAdapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_detail); // ton layout chapitres

        // 1) Récupérer les extras
        courseId = getIntent().getIntExtra(EXTRA_COURSE_ID, -1);
        courseTitle = getIntent().getStringExtra(EXTRA_COURSE_TITLE);
        courseCategory = getIntent().getStringExtra(EXTRA_COURSE_CATEGORY);

        if (courseTitle == null) courseTitle = "";
        if (courseCategory == null) courseCategory = "";

        // 2) Lier les vues
        toolbar = findViewById(R.id.toolbar);
        txtCourseTitle = findViewById(R.id.txtCourseTitle);
        txtCourseCategory = findViewById(R.id.txtCourseCategory);
        edtChapterTitle = findViewById(R.id.edtChapterTitle);
        edtChapterDescription = findViewById(R.id.edtChapterDescription);
        btnChooseFile = findViewById(R.id.btnChooseFile);
        btnAddChapter = findViewById(R.id.btnAddChapter);
        recyclerChapters = findViewById(R.id.recyclerChapters);

        // Toolbar : flèche retour
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }

        // 3) Afficher les infos du cours
        txtCourseTitle.setText(courseTitle.isEmpty() ? "Cours" : courseTitle);

        if (courseCategory.isEmpty()) {
            txtCourseCategory.setText("Catégorie : —");
        } else {
            txtCourseCategory.setText("Catégorie : " + courseCategory);
        }


        // 4) Configurer la liste des chapitres
        recyclerChapters.setLayoutManager(new LinearLayoutManager(this));
        chapterAdapter = new ChapterAdapter(this, chapterList, courseTitle);
        recyclerChapters.setAdapter(chapterAdapter);

        // 5) Bouton "Choisir fichier" (placeholder)
        btnChooseFile.setOnClickListener(v ->
                Toast.makeText(this,
                        "Sélection de fichier (PDF / image) à implémenter plus tard",
                        Toast.LENGTH_SHORT).show()
        );

        // 6) Bouton "Ajouter chapitre" (pour l'instant juste message)
        btnAddChapter.setOnClickListener(v -> onAddChapterClicked());

        // 7) Charger les chapitres depuis l’API
        if (courseId != -1) {
            loadChaptersFromApi();
        } else {
            Toast.makeText(this, "ID du cours invalide", Toast.LENGTH_SHORT).show();
        }
    }

    // --------------------------------------------------------------------
    // 🔹 Charger chapitres : GET /api/courses/{courseId}/chapters
    // --------------------------------------------------------------------
    private void loadChaptersFromApi() {
        ApiService api = ApiClient.getApiService(this);

        api.getChapters(courseId).enqueue(new Callback<List<Chapter>>() {
            @Override
            public void onResponse(Call<List<Chapter>> call, Response<List<Chapter>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(ChaptersActivity.this,
                            "Erreur chargement chapitres (" + response.code() + ")",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                chapterList.clear();
                chapterList.addAll(response.body());
                chapterAdapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Call<List<Chapter>> call, Throwable t) {
                Toast.makeText(ChaptersActivity.this,
                        "Erreur réseau : " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --------------------------------------------------------------------
    // 🔹 Ajouter un chapitre : pour l’instant juste validation + Toast
    // (on branchera POST /api/courses/{courseId}/chapters + upload ensuite)
    // --------------------------------------------------------------------
    private void onAddChapterClicked() {
        String title = getTextSafe(edtChapterTitle);
        String description = getTextSafe(edtChapterDescription);

        if (title.isEmpty()) {
            edtChapterTitle.setError("Titre obligatoire");
            return;
        }

        Toast.makeText(this,
                "Création de chapitre via API à implémenter (" + title + ")",
                Toast.LENGTH_SHORT).show();

        // plus tard :
        // - POST /api/courses/{courseId}/chapters
        // - upload fichier sur /api/chapters/{chapterId}/documents
        // - reload de loadChaptersFromApi()
    }

    private String getTextSafe(TextInputEditText edt) {
        return edt != null && edt.getText() != null
                ? edt.getText().toString().trim()
                : "";
    }
}
