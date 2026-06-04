package com.univ.questionnaire.models;

public class QuestionNumerique extends Question {

    public QuestionNumerique() {
        this.type = "NUMERIQUE";
    }

    public QuestionNumerique(int id, String texteQuestion) {
        super(id, texteQuestion, "NUMERIQUE");
    }
}
