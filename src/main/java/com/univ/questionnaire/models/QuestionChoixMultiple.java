package com.univ.questionnaire.models;

import java.util.ArrayList;
import java.util.List;

public class QuestionChoixMultiple extends Question {
    private List<String> options;

    public QuestionChoixMultiple() {
        this.type = "CHOIX_MULTIPLE";
        this.options = new ArrayList<>();
    }

    public QuestionChoixMultiple(int id, String texteQuestion, List<String> options) {
        super(id, texteQuestion, "CHOIX_MULTIPLE");
        this.options = options != null ? options : new ArrayList<>();
    }

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }
}
