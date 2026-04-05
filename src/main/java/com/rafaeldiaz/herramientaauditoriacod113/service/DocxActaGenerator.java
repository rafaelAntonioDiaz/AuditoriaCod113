package com.rafaeldiaz.herramientaauditoriacod113.service;

import com.rafaeldiaz.herramientaauditoriacod113.domain.ActaReunion;
import com.rafaeldiaz.herramientaauditoriacod113.domain.RevisionHC;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class DocxActaGenerator {

    public byte[] generarDocx(ActaReunion acta) throws IOException {
        try (XWPFDocument document = new XWPFDocument()) {
            XWPFParagraph header = document.createParagraph();
            header.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = header.createRun();
            titleRun.setBold(true);
            titleRun.setText("ACTA DE REUNIÓN No. " + (acta.getNumeroActa() != null ? acta.getNumeroActa() : "____"));

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.write(out);
            return out.toByteArray();
        }
    }
}
