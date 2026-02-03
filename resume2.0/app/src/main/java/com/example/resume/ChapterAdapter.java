package com.example.resume;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChapterAdapter extends RecyclerView.Adapter<ChapterAdapter.ChapterViewHolder> {

    private final Context context;
    private final List<Chapter> chapterList;
    private final String courseTitle;   // 🔹 titre du cours parent

    public ChapterAdapter(Context context, List<Chapter> chapterList, String courseTitle) {
        this.context = context;
        this.chapterList = chapterList;
        this.courseTitle = courseTitle;
    }

    @NonNull
    @Override
    public ChapterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_chapter, parent, false);
        return new ChapterViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChapterViewHolder holder, int position) {
        Chapter chapter = chapterList.get(position);

        holder.txtTitle.setText(chapter.getTitle());
        holder.txtDescription.setText(chapter.getDescription());
        holder.txtFileName.setText(chapter.getFileName());

        // 🔵 Bouton "Résumé" → ouvre l'écran de résumé avec les bons extras
        holder.btnResume.setOnClickListener(v -> {
            Intent intent = new Intent(context, ChapterSummaryActivity.class);
            intent.putExtra(ChapterSummaryActivity.EXTRA_CHAPTER_ID, chapter.getId());
            intent.putExtra(ChapterSummaryActivity.EXTRA_CHAPTER_TITLE, chapter.getTitle());
            intent.putExtra(ChapterSummaryActivity.EXTRA_COURSE_TITLE, courseTitle);
            context.startActivity(intent);
        });

        // 🟣 Partager (pour l’instant juste un Toast, on branchera l’API plus tard)
        holder.btnShare.setOnClickListener(v ->
                Toast.makeText(context, "Partager : " + chapter.getTitle(), Toast.LENGTH_SHORT).show()
        );

        // 🔴 Supprimer : confirmation + appel API
        holder.btnDelete.setOnClickListener(v -> {
            int adapterPosition = holder.getAdapterPosition();
            if (adapterPosition == RecyclerView.NO_POSITION) return;

            Chapter ch = chapterList.get(adapterPosition);

            new AlertDialog.Builder(context)
                    .setTitle("Supprimer le chapitre")
                    .setMessage("Voulez-vous vraiment supprimer « " + ch.getTitle() + " » ?\n" +
                            "Les documents, résumés et quiz associés seront également supprimés.")
                    .setPositiveButton("Supprimer", (dialog, which) ->
                            deleteChapterFromApi(ch, adapterPosition))
                    .setNegativeButton("Annuler", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return chapterList.size();
    }

    // --------------------------------------------------------------------
    // Appel API pour supprimer un chapitre
    // --------------------------------------------------------------------
    private void deleteChapterFromApi(Chapter chapter, int position) {
        ApiService api = ApiClient.getApiService(context);

        Toast.makeText(context, "Suppression du chapitre...", Toast.LENGTH_SHORT).show();

        api.deleteChapter(chapter.getId()).enqueue(new Callback<SimpleResponse>() {
            @Override
            public void onResponse(Call<SimpleResponse> call, Response<SimpleResponse> response) {
                if (!response.isSuccessful()) {
                    String msg = "Erreur suppression (" + response.code() + ")";
                    try {
                        if (response.errorBody() != null) {
                            msg += " : " + response.errorBody().string();
                        }
                    } catch (Exception ignored) {
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show();
                    return;
                }

                // Succès : on enlève le chapitre de la liste locale
                if (position >= 0 && position < chapterList.size()) {
                    chapterList.remove(position);
                    notifyItemRemoved(position);
                }

                String backendMsg = (response.body() != null && response.body().getMsg() != null)
                        ? response.body().getMsg()
                        : "Chapitre supprimé";
                Toast.makeText(context, backendMsg, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(Call<SimpleResponse> call, Throwable t) {
                Toast.makeText(context,
                        "Erreur réseau lors de la suppression : " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    // --------------------------------------------------------------------
    // ViewHolder
    // --------------------------------------------------------------------
    static class ChapterViewHolder extends RecyclerView.ViewHolder {

        TextView txtTitle, txtDescription, txtFileName;
        MaterialButton btnResume, btnShare, btnDelete;

        public ChapterViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtChapterTitle);
            txtDescription = itemView.findViewById(R.id.txtChapterDescription);
            txtFileName = itemView.findViewById(R.id.txtFileName);
            btnResume = itemView.findViewById(R.id.btnResume);
            btnShare = itemView.findViewById(R.id.btnShareChapter);
            btnDelete = itemView.findViewById(R.id.btnDeleteChapter);
        }
    }
}
