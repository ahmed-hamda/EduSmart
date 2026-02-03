package com.example.resume;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.CourseViewHolder> {

    public interface OnCourseActionsListener {
        void onChaptersClick(CourseDto course);
        void onEditClick(CourseDto course);
        void onDeleteClick(CourseDto course);
        void onShareClick(CourseDto course);
    }

    private List<CourseDto> courses = new ArrayList<>();
    private final OnCourseActionsListener listener;

    // map category_id -> CategoryDto
    private final Map<Integer, CategoryDto> categoryMap = new HashMap<>();

    public CourseAdapter(OnCourseActionsListener listener) {
        this.listener = listener;
    }

    public void setCourses(List<CourseDto> newCourses) {
        this.courses = (newCourses != null) ? newCourses : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setCategories(List<CategoryDto> categories) {
        categoryMap.clear();
        if (categories != null) {
            for (CategoryDto c : categories) {
                categoryMap.put(c.getId(), c);
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_course, parent, false);
        return new CourseViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        CourseDto course = courses.get(position);
        holder.bind(course, listener, categoryMap);
    }

    @Override
    public int getItemCount() {
        return courses.size();
    }

    static class CourseViewHolder extends RecyclerView.ViewHolder {

        ImageView imgCourse;
        TextView txtCategory, txtTitle;
        MaterialButton btnChapters, btnEdit, btnDelete, btnShare;
        CardView cardRoot;

        public CourseViewHolder(@NonNull View itemView) {
            super(itemView);
            cardRoot = (CardView) itemView;
            imgCourse = itemView.findViewById(R.id.imgCourse);
            txtCategory = itemView.findViewById(R.id.txtCategory);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            btnChapters = itemView.findViewById(R.id.btnChapters);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnShare = itemView.findViewById(R.id.btnShare);
        }

        public void bind(CourseDto course,
                         OnCourseActionsListener listener,
                         Map<Integer, CategoryDto> categoryMap) {

            txtTitle.setText(course.getTitre());

            String catName = "Sans catégorie";
            CategoryDto cat = null;

            if (course.getCategoryId() != null) {
                cat = categoryMap.get(course.getCategoryId());
            }
            if (cat != null && cat.getName() != null && !cat.getName().trim().isEmpty()) {
                catName = cat.getName();
            }

            // 🔹 On affiche la catégorie dans la carte
            txtCategory.setText(catName);

            // 🔹 On stocke aussi ce nom dans le DTO pour le réutiliser plus tard
            course.setCategoryName(catName);

            // Image selon la catégorie
            int iconRes = CourseIconMapper.getIcon(catName);
            imgCourse.setImageResource(iconRes);

            cardRoot.setOnClickListener(v -> {
                if (listener != null) listener.onChaptersClick(course);
            });

            btnChapters.setOnClickListener(v -> {
                if (listener != null) listener.onChaptersClick(course);
            });

            btnEdit.setOnClickListener(v -> {
                if (listener != null) listener.onEditClick(course);
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteClick(course);
            });

            btnShare.setOnClickListener(v -> {
                if (listener != null) listener.onShareClick(course);
            });
        }
    }
}
