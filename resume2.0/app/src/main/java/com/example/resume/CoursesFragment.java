package com.example.resume;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CoursesFragment extends Fragment implements CourseAdapter.OnCourseActionsListener {

    private RecyclerView recyclerCourses;
    private MaterialButton btnAddCourse;

    private CourseAdapter adapter;
    private ApiService apiService;

    private final List<CategoryDto> categories = new ArrayList<>();

    public CoursesFragment() { }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_courses, container, false);

        recyclerCourses = root.findViewById(R.id.recyclerCourses);
        btnAddCourse = root.findViewById(R.id.btnAddCourse);

        recyclerCourses.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new CourseAdapter(this);
        recyclerCourses.setAdapter(adapter);

        apiService = ApiClient.getClient(requireContext()).create(ApiService.class);

        btnAddCourse.setOnClickListener(v -> showAddCourseDialog());

        // D'abord charger les catégories, puis les cours
        loadCategories();

        return root;
    }

    // -----------------------------
    // CATEGORIES
    // -----------------------------
    private void loadCategories() {
        apiService.getCategories().enqueue(new Callback<List<CategoryDto>>() {
            @Override
            public void onResponse(Call<List<CategoryDto>> call, Response<List<CategoryDto>> response) {
                if (!isAdded()) return;

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(requireContext(),
                            "Erreur chargement catégories (" + response.code() + ")",
                            Toast.LENGTH_SHORT).show();
                    // on charge quand même les cours
                    loadCourses();
                    return;
                }

                categories.clear();
                categories.addAll(response.body());

                adapter.setCategories(categories);

                // Ensuite on charge les cours
                loadCourses();
            }

            @Override
            public void onFailure(Call<List<CategoryDto>> call, Throwable t) {
                if (!isAdded()) return;

                Toast.makeText(requireContext(),
                        "Erreur réseau catégories : " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
                loadCourses();
            }
        });
    }

    // -----------------------------
    // COURS
    // -----------------------------
    private void loadCourses() {
        apiService.getCourses().enqueue(new Callback<List<CourseDto>>() {
            @Override
            public void onResponse(Call<List<CourseDto>> call, Response<List<CourseDto>> response) {
                if (!isAdded()) return;

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(requireContext(),
                            "Erreur chargement cours (" + response.code() + ")",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                adapter.setCourses(response.body());
            }

            @Override
            public void onFailure(Call<List<CourseDto>> call, Throwable t) {
                if (!isAdded()) return;

                Toast.makeText(requireContext(),
                        "Erreur réseau cours : " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // -----------------------------
    // Dialog : Ajouter un cours
    // -----------------------------
    private void showAddCourseDialog() {
        if (!isAdded()) return;

        if (categories.isEmpty()) {
            Toast.makeText(requireContext(),
                    "Les catégories ne sont pas encore chargées",
                    Toast.LENGTH_SHORT).show();
            loadCategories();
            return;
        }

        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_course, null);
        EditText edtCourseTitle = dialogView.findViewById(R.id.edtCourseTitle);
        Spinner spinnerCategory = dialogView.findViewById(R.id.spinnerCategory);

        List<String> names = new ArrayList<>();
        for (CategoryDto c : categories) {
            names.add(c.getName());
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                names
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(spinnerAdapter);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("Nouveau cours")
                .setView(dialogView)
                .setPositiveButton("Ajouter", null)
                .setNegativeButton("Annuler", (d, which) -> d.dismiss())
                .create();

        dialog.setOnShowListener(dlg -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {
                        String titre = edtCourseTitle.getText().toString().trim();
                        int position = spinnerCategory.getSelectedItemPosition();

                        if (titre.isEmpty()) {
                            edtCourseTitle.setError("Titre obligatoire");
                            return;
                        }
                        if (position < 0 || position >= categories.size()) {
                            Toast.makeText(requireContext(),
                                    "Sélectionnez une catégorie",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        CategoryDto selected = categories.get(position);
                        createCourse(titre, selected, dialog);
                    });
        });

        dialog.show();
    }

    private void createCourse(String titre, CategoryDto selected, AlertDialog dialog) {
        // image_url backend : tu peux utiliser selected.getImageUrl() si tu la configures dans Supabase
        CourseCreateRequest req = new CourseCreateRequest(
                titre,
                selected.getId(),
                selected.getImageUrl()
        );

        apiService.createCourse(req).enqueue(new Callback<CourseDto>() {
            @Override
            public void onResponse(Call<CourseDto> call, Response<CourseDto> response) {
                if (!isAdded()) return;

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(requireContext(),
                            "Erreur création (" + response.code() + ")",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                Toast.makeText(requireContext(),
                        "Cours ajouté : " + response.body().getTitre(),
                        Toast.LENGTH_SHORT).show();

                dialog.dismiss();
                loadCourses();
            }

            @Override
            public void onFailure(Call<CourseDto> call, Throwable t) {
                if (!isAdded()) return;

                Toast.makeText(requireContext(),
                        "Erreur réseau : " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // -----------------------------
    // Actions de la card
    // -----------------------------
    @Override
    public void onChaptersClick(CourseDto course) {
        Intent intent = new Intent(getContext(), CourseDetailActivity.class);
        intent.putExtra(CourseDetailActivity.EXTRA_COURSE_ID, course.getId());
        intent.putExtra(CourseDetailActivity.EXTRA_COURSE_TITLE, course.getTitre());

        // 🔴 AVANT : tu mettais peut-être "" ou rien
        // 🔵 MAINTENANT : on utilise le nom mis par l'adapter
        intent.putExtra(CourseDetailActivity.EXTRA_COURSE_CATEGORY, course.getCategoryName());

        startActivity(intent);
    }



    @Override
    public void onEditClick(CourseDto course) {
        // TODO : dialog pour renommer / changer catégorie
        Toast.makeText(requireContext(),
                "Modifier : " + course.getTitre(),
                Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDeleteClick(CourseDto course) {
        if (!isAdded()) return;

        new AlertDialog.Builder(requireContext())
                .setTitle("Supprimer le cours")
                .setMessage("Voulez-vous vraiment supprimer \"" + course.getTitre() + "\" ?")
                .setPositiveButton("Supprimer", (d, which) -> {
                    apiService.deleteCourse(course.getId())
                            .enqueue(new Callback<SimpleResponse>() {
                                @Override
                                public void onResponse(Call<SimpleResponse> call,
                                                       Response<SimpleResponse> response) {
                                    if (!isAdded()) return;

                                    if (!response.isSuccessful()) {
                                        Toast.makeText(requireContext(),
                                                "Erreur suppression (" + response.code() + ")",
                                                Toast.LENGTH_SHORT).show();
                                        return;
                                    }

                                    Toast.makeText(requireContext(),
                                            "Cours supprimé",
                                            Toast.LENGTH_SHORT).show();
                                    loadCourses();
                                }

                                @Override
                                public void onFailure(Call<SimpleResponse> call, Throwable t) {
                                    if (!isAdded()) return;

                                    Toast.makeText(requireContext(),
                                            "Erreur réseau : " + t.getMessage(),
                                            Toast.LENGTH_SHORT).show();
                                }
                            });
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    @Override
    public void onShareClick(CourseDto course) {
        // TODO : ouvrir écran de partage
        Toast.makeText(requireContext(),
                "Partager : " + course.getTitre(),
                Toast.LENGTH_SHORT).show();
    }
}
