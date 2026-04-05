package com.rafaeldiaz.herramientaauditoriacod113.service;

import com.rafaeldiaz.herramientaauditoriacod113.domain.RevisionHC;
import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTShd;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STShd;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class DocxRevisionHCGenerator {

    public byte[] generarDocx(RevisionHC revision) throws IOException {
        try (XWPFDocument document = new XWPFDocument()) {
            XWPFParagraph title = document.createParagraph();
            title.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = title.createRun();
            titleRun.setBold(true);
            titleRun.setFontSize(14);
            titleRun.setText("REVISIÓN DE HISTORIA CLÍNICA NIÑOS Y NIÑAS CON DESNUTRICIÓN AGUDA");

            // Tabla de identificación
            XWPFTable idTable = document.createTable(2, 2);
            idTable.getRow(0).getCell(0).setText("IPS:");
            idTable.getRow(0).getCell(1).setText(revision.getSesion() != null && revision.getSesion().getIpsAuditada() != null ? 
                revision.getSesion().getIpsAuditada().getNombre() : "N/A");
            idTable.getRow(1).getCell(0).setText("Paciente:");
            idTable.getRow(1).getCell(1).setText(revision.getCaso() != null ? 
                revision.getCaso().getPrimerNombre() + " " + revision.getCaso().getPrimerApellido() : "N/A");

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.write(out);
            return out.toByteArray();
        }
    }
}
