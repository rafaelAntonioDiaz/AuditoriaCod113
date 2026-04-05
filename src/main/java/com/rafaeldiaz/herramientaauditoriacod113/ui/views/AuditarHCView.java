package com.rafaeldiaz.herramientaauditoriacod113.ui.views;

import com.rafaeldiaz.herramientaauditoriacod113.service.PDFExtractorService;
import com.rafaeldiaz.herramientaauditoriacod113.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@PageTitle("Paso 3: Auditar HC | Auditoría DNT")
@Route(value = "auditar", layout = MainLayout.class)
public class AuditarHCView extends VerticalLayout {

    public AuditarHCView(PDFExtractorService extractorService) {
        add(new H2("Paso 3: Subir Historia Clínica (PDF)"));

        MemoryBuffer buffer = new MemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes(".pdf");

        Button nextBtn = new Button("Procesar y Revisar", e -> {
            try {
                Notification.show("PDF procesado con éxito");
                getUI().ifPresent(ui -> ui.navigate(RevisionHCEditorView.class));
            } catch (Exception ex) {
                Notification.show("Error al procesar PDF", 5000, Notification.Position.MIDDLE);
            }
        });

        add(upload, nextBtn);
    }
}
