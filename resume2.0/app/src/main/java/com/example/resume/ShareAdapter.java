package com.example.resume;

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

public class ShareAdapter extends RecyclerView.Adapter<ShareAdapter.ShareViewHolder> {

    private final Context context;
    private final List<ShareItem> shares;

    public ShareAdapter(Context context, List<ShareItem> shares) {
        this.context = context;
        this.shares = shares;
    }

    @NonNull
    @Override
    public ShareViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_share, parent, false);
        return new ShareViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ShareViewHolder holder, int position) {
        ShareItem item = shares.get(position);

        holder.txtTitle.setText(item.getTitle());
        String meta = "De : " + item.getFromName() + "  •  " + item.getDate();
        holder.txtMeta.setText(meta);
        holder.txtType.setText(item.getType());
        holder.txtCourse.setText("  •  " + item.getCourseName());

        // Ouvrir : pour l'instant on renvoie vers l'écran Résumé (si type = Résumé)
        holder.btnOpen.setOnClickListener(v -> {
            if ("Résumé".equalsIgnoreCase(item.getType())) {
                Intent intent = new Intent(context, ChapterSummaryActivity.class);
                intent.putExtra("courseTitle", item.getCourseName());
                intent.putExtra("chapterTitle", item.getTitle());
                context.startActivity(intent);
            } else {
                Toast.makeText(context, "Ouverture de " + item.getType() + " à implémenter", Toast.LENGTH_SHORT).show();
            }
        });

        // Ajouter à mes cours
        holder.btnAdd.setOnClickListener(v ->
                Toast.makeText(context,
                        "Ajouter « " + item.getTitle() + " » à mes cours (à implémenter backend)",
                        Toast.LENGTH_SHORT).show());

        // Supprimer le partage (local pour l'instant)
        holder.btnDelete.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                shares.remove(pos);
                notifyItemRemoved(pos);
                Toast.makeText(context, "Partage supprimé", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return shares.size();
    }

    static class ShareViewHolder extends RecyclerView.ViewHolder {

        TextView txtTitle, txtMeta, txtType, txtCourse;
        MaterialButton btnOpen, btnAdd, btnDelete;

        public ShareViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtShareTitle);
            txtMeta = itemView.findViewById(R.id.txtShareMeta);
            txtType = itemView.findViewById(R.id.txtShareType);
            txtCourse = itemView.findViewById(R.id.txtShareCourse);
            btnOpen = itemView.findViewById(R.id.btnOpenShare);
            btnAdd = itemView.findViewById(R.id.btnAddToMyCourses);
            btnDelete = itemView.findViewById(R.id.btnDeleteShare);
        }
    }
}
