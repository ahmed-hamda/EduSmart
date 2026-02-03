package com.example.resume;

public class QuizQuestion {

    private String text;
    private boolean answerTrue;   // vraie réponse (true = Vrai, false = Faux)
    private int selected = -1;    // -1 = rien, 1 = Vrai, 0 = Faux

    public QuizQuestion(String text, boolean answerTrue) {
        this.text = text;
        this.answerTrue = answerTrue;
    }

    public String getText() {
        return text;
    }

    public boolean isAnswerTrue() {
        return answerTrue;
    }

    public int getSelected() {
        return selected;
    }

    public void setSelected(int selected) {
        this.selected = selected;
    }
}
