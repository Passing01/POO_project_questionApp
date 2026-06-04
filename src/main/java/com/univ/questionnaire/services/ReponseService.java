package com.univ.questionnaire.services;

import com.univ.questionnaire.dao.ReponseDao;
import com.univ.questionnaire.exceptions.ReponseIncompleteException;
import com.univ.questionnaire.models.Reponse;
import com.univ.questionnaire.models.Questionnaire;

import java.util.List;

public class ReponseService {
    private ReponseDao reponseDao;

    public ReponseService() {
        this.reponseDao = new ReponseDao();
    }

    public void soumettreReponses(List<Reponse> reponses, Questionnaire questionnaire) throws ReponseIncompleteException {
        if (reponses.size() < questionnaire.getQuestions().size()) {
            throw new ReponseIncompleteException("Toutes les questions doivent avoir une réponse.");
        }
        
        for (Reponse r : reponses) {
            if (r.getValeurReponse() == null || r.getValeurReponse().trim().isEmpty()) {
                throw new ReponseIncompleteException("Une réponse ne peut pas être vide.");
            }
            reponseDao.save(r);
        }
    }
}
