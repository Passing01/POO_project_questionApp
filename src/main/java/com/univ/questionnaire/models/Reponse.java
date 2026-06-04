package com.univ.questionnaire.models;

public class Reponse {
    private int id;
    private Participant participant;
    private Question question;
    private Questionnaire questionnaire;
    private String valeurReponse;

    public Reponse() {
    }

    public Reponse(int id, Participant participant, Question question, Questionnaire questionnaire, String valeurReponse) {
        this.id = id;
        this.participant = participant;
        this.question = question;
        this.questionnaire = questionnaire;
        this.valeurReponse = valeurReponse;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Participant getParticipant() { return participant; }
    public void setParticipant(Participant participant) { this.participant = participant; }

    public Question getQuestion() { return question; }
    public void setQuestion(Question question) { this.question = question; }

    public Questionnaire getQuestionnaire() { return questionnaire; }
    public void setQuestionnaire(Questionnaire questionnaire) { this.questionnaire = questionnaire; }

    public String getValeurReponse() { return valeurReponse; }
    public void setValeurReponse(String valeurReponse) { this.valeurReponse = valeurReponse; }
}
