package com.example.resume;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuizQuestionAdapter extends RecyclerView.Adapter<QuizQuestionAdapter.QuizQuestionViewHolder> {

    private final Context context;
    private final List<Question> questions;

    // index choisi par l'utilisateur pour chaque question (-1 = rien)
    private final List<Integer> selectedIndices;

    // corrections renvoyées par l'API (id de question -> détail)
    private Map<String, QuizSubmitResponse.Detail> corrections = new HashMap<>();

    public QuizQuestionAdapter(Context context, List<Question> questions) {
        this.context = context;
        this.questions = (questions != null) ? questions : new ArrayList<>();
        this.selectedIndices = new ArrayList<>();
        for (int i = 0; i < this.questions.size(); i++) {
            selectedIndices.add(-1);
        }
    }

    @NonNull
    @Override
    public QuizQuestionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_quiz_question, parent, false);
        return new QuizQuestionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull QuizQuestionViewHolder holder, int position) {
        Question q = questions.get(position);

        holder.txtQuestionNumber.setText("Q" + (position + 1));
        holder.txtQuestionText.setText(q.getText());

        holder.radioGroup.setOnCheckedChangeListener(null);
        holder.radioGroup.removeAllViews();

        // Si type = boolean -> Vrai / Faux
        if ("boolean".equalsIgnoreCase(q.getType())) {
            RadioButton rbTrue = new RadioButton(context);
            rbTrue.setText("Vrai");
            holder.radioGroup.addView(rbTrue);

            RadioButton rbFalse = new RadioButton(context);
            rbFalse.setText("Faux");
            holder.radioGroup.addView(rbFalse);

        } else {
            // type = mcq → options de la question
            if (q.getOptions() != null) {
                for (int i = 0; i < q.getOptions().size(); i++) {
                    RadioButton rb = new RadioButton(context);
                    rb.setText(q.getOptions().get(i));
                    holder.radioGroup.addView(rb);
                }
            }
        }

        // Restaurer la réponse sélectionnée si existante
        int selectedIndex = selectedIndices.get(position);
        if (selectedIndex >= 0 && selectedIndex < holder.radioGroup.getChildCount()) {
            ((RadioButton) holder.radioGroup.getChildAt(selectedIndex)).setChecked(true);
        } else {
            holder.radioGroup.clearCheck();
        }

        holder.radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            View rb = group.findViewById(checkedId);
            int idx = group.indexOfChild(rb);
            selectedIndices.set(position, idx);
        });

        // --- Feedback après validation ---
        QuizSubmitResponse.Detail detail = corrections.get(q.getId());
        if (detail == null) {
            holder.txtFeedback.setVisibility(View.GONE);
            holder.txtFeedback.setText("");
        } else {
            String feedback;
            if (detail.isOk()) {
                feedback = "✅ Bonne réponse.";
            } else {
                // Construire un texte "Réponse attendue : ..."
                List<Integer> expected = detail.getExpected();
                List<String> labels = new ArrayList<>();

                if (q.getOptions() != null && !q.getOptions().isEmpty()) {
                    for (Integer idx : expected) {
                        if (idx >= 0 && idx < q.getOptions().size()) {
                            labels.add(q.getOptions().get(idx));
                        }
                    }
                } else {
                    // cas boolean sans options, on mappe 0 -> Vrai, 1 -> Faux
                    for (Integer idx : expected) {
                        if (idx == 0) labels.add("Vrai");
                        else if (idx == 1) labels.add("Faux");
                    }
                }

                String attendu = labels.isEmpty()
                        ? "voir la correction."
                        : android.text.TextUtils.join(", ", labels);

                feedback = "❌ Mauvaise réponse. Réponse attendue : " + attendu;
            }
            holder.txtFeedback.setVisibility(View.VISIBLE);
            holder.txtFeedback.setText(feedback);
        }
    }

    @Override
    public int getItemCount() {
        return questions.size();
    }

    // -----------------------------
    // Récupérer les réponses pour l'API
    // -----------------------------
    public Map<String, List<Integer>> getUserAnswers() {
        Map<String, List<Integer>> map = new HashMap<>();

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            int idx = selectedIndices.get(i);

            if (idx >= 0) {
                map.put(q.getId(), Collections.singletonList(idx));
            } else {
                map.put(q.getId(), Collections.singletonList(-1)); // aucune réponse
            }
        }
        return map;
    }

    // -----------------------------
    // Appliquer les corrections renvoyées par le backend
    // -----------------------------
    public void applyCorrections(Map<String, QuizSubmitResponse.Detail> correctionMap) {
        if (correctionMap == null) {
            this.corrections = new HashMap<>();
        } else {
            this.corrections = correctionMap;
        }
        notifyDataSetChanged();
    }

    public void resetAnswers() {
        for (int i = 0; i < selectedIndices.size(); i++) {
            selectedIndices.set(i, -1);
        }
        corrections.clear();
        notifyDataSetChanged();
    }

    static class QuizQuestionViewHolder extends RecyclerView.ViewHolder {

        TextView txtQuestionNumber;
        TextView txtQuestionText;
        RadioGroup radioGroup;
        TextView txtFeedback;

        public QuizQuestionViewHolder(@NonNull View itemView) {
            super(itemView);
            txtQuestionNumber = itemView.findViewById(R.id.txtQuestionNumber);
            txtQuestionText = itemView.findViewById(R.id.txtQuestionText);
            radioGroup = itemView.findViewById(R.id.radioGroupAnswers);
            txtFeedback = itemView.findViewById(R.id.txtQuestionFeedback);
        }
    }
}
