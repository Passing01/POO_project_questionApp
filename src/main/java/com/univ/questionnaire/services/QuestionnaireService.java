package com.univ.questionnaire.services;

import com.univ.questionnaire.dao.QuestionnaireDao;
import com.univ.questionnaire.dao.QuestionDao;
import com.univ.questionnaire.exceptions.QuestionnaireInvalideException;
import com.univ.questionnaire.models.Questionnaire;
import com.univ.questionnaire.models.Question;

import java.util.List;
import java.util.Optional;

public class QuestionnaireService {
    private QuestionnaireDao questionnaireDao;
    private QuestionDao questionDao;

    public QuestionnaireService() {
        this.questionnaireDao = new QuestionnaireDao();
        this.questionDao = new QuestionDao();
    }

    /**
     * Crée un nouveau questionnaire avec ses questions en base de données.
     * @throws QuestionnaireInvalideException si le titre est vide ou s'il n'y a pas de questions
     */
    public void creerQuestionnaire(Questionnaire questionnaire) throws QuestionnaireInvalideException {
        if (questionnaire.getTitre() == null || questionnaire.getTitre().trim().isEmpty()) {
            throw new QuestionnaireInvalideException("Le titre du questionnaire est obligatoire.");
        }
        if (questionnaire.getQuestions() == null || questionnaire.getQuestions().isEmpty()) {
            throw new QuestionnaireInvalideException("Le questionnaire doit contenir au moins une question.");
        }

        questionnaireDao.save(questionnaire);

        for (Question q : questionnaire.getQuestions()) {
            questionDao.save(q, questionnaire.getId());
        }
    }

    /**
     * Retourne la liste complète des questionnaires.
     */
    public List<Questionnaire> listerQuestionnaires() {
        return questionnaireDao.getAll();
    }

    /**
     * Récupère un questionnaire par son ID, avec ses questions chargées.
     */
    public Optional<Questionnaire> getQuestionnaireAvecQuestions(int id) {
        Optional<Questionnaire> opt = questionnaireDao.get(id);
        opt.ifPresent(q -> q.setQuestions(questionDao.getByQuestionnaireId(q.getId())));
        return opt;
    }

    /**
     * Met à jour le titre et la description d'un questionnaire existant.
     * Supprime les anciennes questions et réinsère les nouvelles.
     */
    public void modifierQuestionnaire(Questionnaire questionnaire) throws QuestionnaireInvalideException {
        if (questionnaire.getTitre() == null || questionnaire.getTitre().trim().isEmpty()) {
            throw new QuestionnaireInvalideException("Le titre du questionnaire est obligatoire.");
        }

        questionnaireDao.update(questionnaire);

        // Supprimer les anciennes questions puis réinsérer
        questionDao.deleteByQuestionnaireId(questionnaire.getId());
        if (questionnaire.getQuestions() != null) {
            for (Question q : questionnaire.getQuestions()) {
                questionDao.save(q, questionnaire.getId());
            }
        }
    }

    /**
     * Supprime un questionnaire et toutes ses données associées (cascade SQL).
     */
    public void supprimerQuestionnaire(Questionnaire questionnaire) {
        questionnaireDao.delete(questionnaire);
    }
}
