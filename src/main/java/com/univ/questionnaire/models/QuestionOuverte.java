package com.univ.questionnaire.models;

public class QuestionOuverte extends Question {
    
    public QuestionOuverte() {
        this.type = "OUVERTE";
    }

    public QuestionOuverte(int id, String texteQuestion) {
        super(id, texteQuestion, "OUVERTE");
    }
}
