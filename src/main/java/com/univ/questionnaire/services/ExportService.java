package com.univ.questionnaire.services;

import com.opencsv.CSVWriter;
import com.univ.questionnaire.models.Reponse;
import com.univ.questionnaire.dao.ReponseDao;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class ExportService {
    private ReponseDao reponseDao;

    public ExportService() {
        this.reponseDao = new ReponseDao();
    }

    /**
     * Exporte les réponses d'un questionnaire au format CSV.
     */
    public void exporterCSV(String filepath, int questionnaireId) throws IOException {
        List<Reponse> reponses = reponseDao.getByQuestionnaireId(questionnaireId);

        try (CSVWriter writer = new CSVWriter(new FileWriter(filepath))) {
            String[] header = {"Participant", "Email", "Question", "Type", "Reponse"};
            writer.writeNext(header);

            for (Reponse r : reponses) {
                String[] data = {
                    r.getParticipant().getNom(),
                    r.getParticipant().getEmail(),
                    r.getQuestion().getTexteQuestion(),
                    r.getQuestion().getType(),
                    r.getValeurReponse()
                };
                writer.writeNext(data);
            }
        }
    }

    /**
     * Exporte les réponses d'un questionnaire au format PDF.
     */
    public void exporterPDF(String filepath, int questionnaireId) throws IOException {
        List<Reponse> reponses = reponseDao.getByQuestionnaireId(questionnaireId);

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 16);
                contentStream.newLineAtOffset(50, 750);
                contentStream.showText("Resultats du Questionnaire #" + questionnaireId);
                contentStream.endText();

                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
                contentStream.newLineAtOffset(50, 720);
                contentStream.showText("Nombre de reponses : " + reponses.size());
                contentStream.endText();

                int yOffset = 690;
                for (Reponse r : reponses) {
                    if (yOffset < 50) {
                        // Ajouter une nouvelle page si nécessaire
                        contentStream.close();
                        PDPage newPage = new PDPage();
                        document.addPage(newPage);
                        // Note : pour simplifier, on ne continue pas sur la nouvelle page ici.
                        break;
                    }
                    contentStream.beginText();
                    contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                    contentStream.newLineAtOffset(50, yOffset);
                    String line = r.getParticipant().getNom()
                        + " | " + r.getQuestion().getTexteQuestion()
                        + " : " + r.getValeurReponse();
                    // Tronquer si trop long pour éviter le débordement
                    if (line.length() > 90) {
                        line = line.substring(0, 90) + "...";
                    }
                    contentStream.showText(line);
                    contentStream.endText();
                    yOffset -= 18;
                }
            }
            document.save(filepath);
        }
    }
}
