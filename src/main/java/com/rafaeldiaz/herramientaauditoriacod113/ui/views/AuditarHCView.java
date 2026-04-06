package com.rafaeldiaz.herramientaauditoriacod113.ui.views;

import com.rafaeldiaz.herramientaauditoriacod113.domain.CasoSivigila;
import com.rafaeldiaz.herramientaauditoriacod113.domain.RevisionHC;
import com.rafaeldiaz.herramientaauditoriacod113.service.PDFExtractorService;
import com.rafaeldiaz.herramientaauditoriacod113.service.RevisionHCService;
import com.rafaeldiaz.herramientaauditoriacod113.ui.MainLayout;
import com.rafaeldiaz.herramientaauditoriacod113.ui.components.PacienteCard;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@PageTitle("Paso 3: Auditar HC | Auditoría DNT")
@Route(value = "auditar", layout = MainLayout.class)
public class AuditarHCView extends VerticalLayout {

    private final PDFExtractorService extractorService;
    private final RevisionHCService revisionService;
    
    private List<CasoSivigila> pacientesAauditar;
    private int currentIndex = 0;

    public AuditarHCView(PDFExtractorService extractorService, RevisionHCService revisionService) {
        this.extractorService = extractorService;
        this.revisionService = revisionService;

        add(new H2("Paso 3: Subir Historia Clínica (PDF)"));

        // Recuperar pacientes de la sesión
        UI ui = UI.getCurrent();
        if (ui != null) {
            VaadinSession session = ui.getSession();
            if (session != null) {
                Set<CasoSivigila> seleccionados = (Set<CasoSivigila>) session.getAttribute("pacientesAauditar");
                if (seleccionados == null || seleccionados.isEmpty()) {
                    add(new Span("No hay pacientes seleccionados para auditar."));
                    return;
                }
                pacientesAauditar = new ArrayList<>(seleccionados);
            } else {
                add(new Span("Error de sesión."));
                return;
            }
        } else {
            add(new Span("Error de UI."));
            return;
        }

        mostrarPacienteActual();
    }

    private void mostrarPacienteActual() {
        removeAll();
        add(new H2("Paso 3: Subir Historia Clínica (PDF)"));
        
        CasoSivigila caso = pacientesAauditar.get(currentIndex);
        add(new Span("Paciente " + (currentIndex + 1) + " de " + pacientesAauditar.size()));
        add(new PacienteCard(caso));

        MemoryBuffer buffer = new MemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes(".pdf");
        int maxFileSizeInBytes = 30 * 1024 * 1024; // 30MB
        upload.setMaxFileSize(maxFileSizeInBytes);
        
        upload.addFileRejectedListener(event -> {
            Notification.show("Archivo rechazado: " + event.getErrorMessage(), 
                    5000, Notification.Position.MIDDLE);
        });

        Button nextBtn = new Button("Procesar y Revisar", e -> {
            try {
                byte[] bytes = buffer.getInputStream().readAllBytes();
                if (bytes.length == 0) {
                    Notification.show("Por favor suba un archivo PDF", 3000, Notification.Position.MIDDLE);
                    return;
                }
                
                Map<Integer, String> texto = extractorService.extraerTextoPorPagina(bytes);
                RevisionHC revision = revisionService.crearRevision(caso, texto);
                
                // Pasar a la vista de revisión
                UI currentUi = UI.getCurrent();
                if (currentUi != null) {
                    VaadinSession session = currentUi.getSession();
                    if (session != null) {
                        session.setAttribute("pdfBytesActual", bytes);
                        session.setAttribute("revisionActual", revision);
                        session.setAttribute("pacientesRestantes", pacientesAauditar.subList(currentIndex + 1, pacientesAauditar.size()));
                        currentUi.navigate(RevisionHCEditorView.class);
                    }
                }

            } catch (IOException ex) {
                Notification.show("Error al leer el archivo PDF", 5000, Notification.Position.MIDDLE);
            } catch (Exception ex) {
                ex.printStackTrace();
                Notification.show("Error al procesar PDF: " + ex.getMessage(), 5000, Notification.Position.MIDDLE);
            }
        });

        add(upload, nextBtn);
    }
}
