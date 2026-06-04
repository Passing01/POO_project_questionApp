package com.univ.questionnaire.services;

import com.univ.questionnaire.models.Questionnaire;
import com.univ.questionnaire.models.Reponse;
import com.univ.questionnaire.dao.ReponseDao;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AnalyseService {
    private ReponseDao reponseDao;

    public AnalyseService() {
        this.reponseDao = new ReponseDao();
    }

    public long compterReponsesPourQuestionnaire(int questionnaireId) {
        List<Reponse> toutesReponses = reponseDao.getAll();
        return toutesReponses.stream()
                .filter(r -> r.getQuestionnaire().getId() == questionnaireId)
                .map(r -> r.getParticipant().getId())
                .distinct()
                .count();
    }

    public Map<String, Long> analyserReponsesQuestion(int questionId) {
        List<Reponse> toutesReponses = reponseDao.getAll();
        return toutesReponses.stream()
                .filter(r -> r.getQuestion().getId() == questionId)
                .collect(Collectors.groupingBy(Reponse::getValeurReponse, Collectors.counting()));
    }
}
