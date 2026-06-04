package com.univ.questionnaire.models;

public abstract class Question {
    protected int id;
    protected String texteQuestion;
    protected String type;

    public Question() {
    }

    public Question(int id, String texteQuestion, String type) {
        this.id = id;
        this.texteQuestion = texteQuestion;
        this.type = type;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getTexteQuestion() { return texteQuestion; }
    public void setTexteQuestion(String texteQuestion) { this.texteQuestion = texteQuestion; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
