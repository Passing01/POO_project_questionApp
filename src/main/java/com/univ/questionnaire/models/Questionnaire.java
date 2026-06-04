package com.univ.questionnaire.models;

import java.util.ArrayList;
import java.util.List;

public class Questionnaire {
    private int id;
    private String titre;
    private String description;
    private List<Question> questions;

    public Questionnaire() {
        this.questions = new ArrayList<>();
    }

    public Questionnaire(int id, String titre, String description) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.questions = new ArrayList<>();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public List<Question> getQuestions() { return questions; }
    public void setQuestions(List<Question> questions) { this.questions = questions; }
    
    public void addQuestion(Question question) {
        if (this.questions == null) this.questions = new ArrayList<>();
        this.questions.add(question);
    }
}
