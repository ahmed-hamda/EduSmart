package com.example.resume;

import android.content.ContentResolver;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CourseDetailActivity extends AppCompatActivity {

    // Clés pour l'Intent (à utiliser depuis CoursesFragment / CourseAdapter)
    public static final String EXTRA_COURSE_ID = "EXTRA_COURSE_ID";
    public static final String EXTRA_COURSE_TITLE = "EXTRA_COURSE_TITLE";
    public static final String EXTRA_COURSE_CATEGORY = "EXTRA_COURSE_CATEGORY";

    private int courseId = -1;
    private String courseTitle = "";
    private String courseCategory = "";

    // UI
    private MaterialToolbar toolbar;
    private TextView txtCourseTitle, txtCourseCategory;
    private TextInputEditText edtChapterTitle, edtChapterDescription;
    private MaterialButton btnChooseFile, btnAddChapter;
    private RecyclerView recyclerChapters;

    // Données
    private final List<Chapter> chapters = new ArrayList<>();
    private ChapterAdapter chapterAdapter;

    // Fichier sélectionné
    private Uri selectedFileUri = null;
    private String selectedFileName = null;

    // File picker (API moderne)
    private ActivityResultLauncher<String> filePickerLauncher;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_detail);

        // 1) Récupérer les infos envoyées par l'écran précédent
        courseId = getIntent().getIntExtra(EXTRA_COURSE_ID, -1);
        courseTitle = getIntent().getStringExtra(EXTRA_COURSE_TITLE);
        courseCategory = getIntent().getStringExtra(EXTRA_COURSE_CATEGORY);

        if (courseTitle == null) courseTitle = "";
        if (courseCategory == null) courseCategory = "";

        // 2) Binder les vues
        toolbar = findViewById(R.id.toolbar);
        txtCourseTitle = findViewById(R.id.txtCourseTitle);
        txtCourseCategory = findViewById(R.id.txtCourseCategory);
        edtChapterTitle = findViewById(R.id.edtChapterTitle);
        edtChapterDescription = findViewById(R.id.edtChapterDescription);
        btnChooseFile = findViewById(R.id.btnChooseFile);
        btnAddChapter = findViewById(R.id.btnAddChapter);
        recyclerChapters = findViewById(R.id.recyclerChapters);

        // Initialiser le file picker
        initFilePicker();

        // Toolbar : flèche retour
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> finish());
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
        chapterAdapter = new ChapterAdapter(this, chapters, courseTitle);
        recyclerChapters.setAdapter(chapterAdapter);

        // 5) Bouton "Choisir un fichier"
        btnChooseFile.setOnClickListener(v -> filePickerLauncher.launch("*/*"));

        // 6) Bouton "Ajouter un chapitre"
        btnAddChapter.setOnClickListener(v -> onAddChapterClicked());

        // 7) Charger les chapitres existants
        if (courseId != -1) {
            loadChaptersFromApi();
        } else {
            Toast.makeText(this, "ID de cours invalide", Toast.LENGTH_SHORT).show();
        }
    }

    // ------------------------------------------------------------
    // File picker
    // ------------------------------------------------------------
    private void initFilePicker() {
        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedFileUri = uri;
                        selectedFileName = getFileNameFromUri(uri);
                        if (selectedFileName == null) selectedFileName = "document";
                        btnChooseFile.setText("Fichier : " + selectedFileName);
                    } else {
                        selectedFileUri = null;
                        selectedFileName = null;
                        btnChooseFile.setText("Choisir un fichier (PDF / image)");
                    }
                }
        );
    }

    // ------------------------------------------------------------
    // GET /api/courses/{courseId}/chapters
    // ------------------------------------------------------------
    private void loadChaptersFromApi() {
        ApiService api = ApiClient.getApiService(this);

        api.getChapters(courseId).enqueue(new Callback<List<Chapter>>() {
            @Override
            public void onResponse(Call<List<Chapter>> call, Response<List<Chapter>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(CourseDetailActivity.this,
                            "Erreur chargement chapitres (" + response.code() + ")",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                chapters.clear();
                chapters.addAll(response.body());
                chapterAdapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Call<List<Chapter>> call, Throwable t) {
                Toast.makeText(CourseDetailActivity.this,
                        "Erreur réseau : " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ------------------------------------------------------------
    // POST /api/courses/{courseId}/chapters (form-data)
    // ------------------------------------------------------------
    private void onAddChapterClicked() {
        String title = getTextSafe(edtChapterTitle);
        String description = getTextSafe(edtChapterDescription);

        if (title.isEmpty()) {
            edtChapterTitle.setError("Titre obligatoire");
            return;
        }

        ApiService api = ApiClient.getApiService(this);

        // Parts texte ("titre" & "description")
        RequestBody titrePart = RequestBody.create(
                MediaType.parse("text/plain"), title
        );
        RequestBody descriptionPart = RequestBody.create(
                MediaType.parse("text/plain"), description
        );

        // Part fichier (optionnelle)
        MultipartBody.Part filePart = null;
        if (selectedFileUri != null) {
            try {
                ContentResolver cr = getContentResolver();
                String mimeType = cr.getType(selectedFileUri);
                if (mimeType == null) mimeType = "application/octet-stream";

                String fileName = (selectedFileName != null) ? selectedFileName : "document";

                InputStream is = cr.openInputStream(selectedFileUri);
                byte[] bytes = getBytesFromInputStream(is);

                RequestBody requestFile = RequestBody.create(MediaType.parse(mimeType), bytes);
                filePart = MultipartBody.Part.createFormData("file", fileName, requestFile);
            } catch (Exception e) {
                Toast.makeText(this,
                        "Erreur lecture fichier : " + e.getMessage(),
                        Toast.LENGTH_SHORT).show();
                return;
            }
        }

        btnAddChapter.setEnabled(false);

        api.createChapter(courseId, titrePart, descriptionPart, filePart)
                .enqueue(new Callback<SimpleResponse>() {
                    @Override
                    public void onResponse(Call<SimpleResponse> call,
                                           Response<SimpleResponse> response) {
                        btnAddChapter.setEnabled(true);

                        if (!response.isSuccessful()) {
                            String backendMessage = "";
                            try {
                                if (response.errorBody() != null) {
                                    backendMessage = response.errorBody().string();
                                }
                            } catch (Exception e) {
                                backendMessage = "Erreur lecture message (" + e.getMessage() + ")";
                            }

                            Toast.makeText(CourseDetailActivity.this,
                                    "Erreur création chapitre (" + response.code() + "): " + backendMessage,
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        SimpleResponse body = response.body();
                        String msg = (body != null && body.getMsg() != null)
                                ? body.getMsg()
                                : "Chapitre ajouté";

                        Toast.makeText(CourseDetailActivity.this, msg, Toast.LENGTH_SHORT).show();

                        // Nettoyer le formulaire + recharger la liste
                        clearForm();
                        loadChaptersFromApi();
                    }

                    @Override
                    public void onFailure(Call<SimpleResponse> call, Throwable t) {
                        btnAddChapter.setEnabled(false);
                        Toast.makeText(CourseDetailActivity.this,
                                "Erreur réseau : " + t.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // ------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------
    private String getTextSafe(TextInputEditText edt) {
        return (edt != null && edt.getText() != null)
                ? edt.getText().toString().trim()
                : "";
    }

    private void clearForm() {
        edtChapterTitle.setText("");
        edtChapterDescription.setText("");
        selectedFileUri = null;
        selectedFileName = null;
        btnChooseFile.setText("Choisir un fichier (PDF / image)");
    }

    private String getFileNameFromUri(Uri uri) {
        String result = null;
        if ("content".equals(uri.getScheme())) {
            Cursor cursor = getContentResolver()
                    .query(uri, null, null, null, null);
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (idx >= 0) {
                        result = cursor.getString(idx);
                    }
                }
            } finally {
                if (cursor != null) cursor.close();
            }
        }
        if (result == null) {
            result = uri.getLastPathSegment();
        }
        return result;
    }

    private byte[] getBytesFromInputStream(InputStream is) throws Exception {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int nRead;
        byte[] data = new byte[4096];
        while ((nRead = is.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        buffer.flush();
        return buffer.toByteArray();
    }
}
