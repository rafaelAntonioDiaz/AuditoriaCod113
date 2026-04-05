package com.rafaeldiaz.herramientaauditoriacod113.ui.views;

import com.rafaeldiaz.herramientaauditoriacod113.domain.SesionAuditoria;
import com.rafaeldiaz.herramientaauditoriacod113.service.SivigilaImportService;
import com.rafaeldiaz.herramientaauditoriacod113.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.Map;

@PageTitle("Paso 1: Importar Reporte | Auditoría DNT")
@Route(value = "importar", layout = MainLayout.class)
public class ImportarReporteView extends VerticalLayout {

    public ImportarReporteView(SivigilaImportService importService) {
        add(new H2("Paso 1: Importar Reporte SIVIGILA (.xlsx)"));

        MemoryBuffer buffer = new MemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes(".xlsx");

        Button importBtn = new Button("Importar y Continuar", e -> {
            try {
                SesionAuditoria sesion = new SesionAuditoria();
                Map<String, Integer> resumen = importService.importarExcel(buffer.getInputStream(), sesion);
                Notification.show("Importados " + resumen.values().stream().mapToInt(Integer::intValue).sum() + " casos.");
                getUI().ifPresent(ui -> ui.navigate(SeleccionarPacientesView.class));
            } catch (Exception ex) {
                Notification.show("Error: " + ex.getMessage(), 5000, Notification.Position.MIDDLE);
            }
        });

        add(upload, importBtn);
    }
}
