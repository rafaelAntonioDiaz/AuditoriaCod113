package com.rafaeldiaz.herramientaauditoriacod113.ui.views;

import com.rafaeldiaz.herramientaauditoriacod113.domain.RevisionHC;
import com.rafaeldiaz.herramientaauditoriacod113.domain.SesionAuditoria;
import com.rafaeldiaz.herramientaauditoriacod113.ui.MainLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;

@PageTitle("Paso 6: Exportar Resultados | Auditoría DNT")
@Route(value = "exportar", layout = MainLayout.class)
public class ExportarView extends VerticalLayout {

    private SesionAuditoria sesionActual;

    public ExportarView() {
        setSpacing(true);
        setPadding(true);

        UI ui = UI.getCurrent();
        if (ui != null && ui.getSession() != null) {
            VaadinSession session = ui.getSession();
            RevisionHC revision = (RevisionHC) session.getAttribute("revisionActual");
            if (revision != null) {
                sesionActual = revision.getSesion();
            }
        }

        if (sesionActual == null) {
            add(new Span("No hay una sesión de auditoría activa."));
            return;
        }

        add(new H2("Paso 6: Exportar Resultados de la Auditoría"));

        int totalPacientes = sesionActual.getRevisiones().size();
        double promedioAdherencia = sesionActual.getRevisiones().stream()
                .mapToDouble(r -> r.getPorcentajeGlobal() != null ? r.getPorcentajeGlobal() : 0)
                .average().orElse(0.0);

        add(new Span("Resumen final:"));
        add(new Span("- Pacientes auditados: " + totalPacientes));
        add(new Span("- Porcentaje de adherencia general: " + String.format("%.2f%%", promedioAdherencia)));

        Button downloadZipBtn = new Button("Generar y Descargar ZIP", e -> {
            // Aquí se llamaría al ZipPackagerService (pendiente de implementación)
            com.vaadin.flow.component.notification.Notification.show("Generando ZIP... (Funcionalidad en desarrollo)");
        });
        downloadZipBtn.getStyle().set("background-color", "var(--lumo-primary-color)");
        downloadZipBtn.getStyle().set("color", "white");

        Button newAuditoriaBtn = new Button("Nueva Auditoría", e -> {
            UI.getCurrent().navigate(InicioView.class);
        });

        add(downloadZipBtn, newAuditoriaBtn);
    }
}
