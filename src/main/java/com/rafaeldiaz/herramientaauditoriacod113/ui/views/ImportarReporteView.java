package com.rafaeldiaz.herramientaauditoriacod113.ui.views;

import com.rafaeldiaz.herramientaauditoriacod113.domain.SesionAuditoria;
import com.rafaeldiaz.herramientaauditoriacod113.repository.SesionAuditoriaRepository;
import com.rafaeldiaz.herramientaauditoriacod113.service.SivigilaImportService;
import com.rafaeldiaz.herramientaauditoriacod113.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.LocalDate;
import java.util.Map;

@PageTitle("Paso 1: Importar Reporte | Auditoría DNT")
@Route(value = "importar", layout = MainLayout.class)
public class ImportarReporteView extends VerticalLayout {

    public ImportarReporteView(SivigilaImportService importService, SesionAuditoriaRepository sesionRepository) {
        setSpacing(true);
        setPadding(true);
        
        add(new H2("Paso 1: Importar Reporte SIVIGILA (.xlsx)"));

        TextField nombreAuditoria = new TextField("Nombre de la Auditoría");
        nombreAuditoria.setPlaceholder("Ej: Auditoría IPS San Nicolas - Abril 2026");
        nombreAuditoria.setWidthFull();

        DatePicker fechaInicio = new DatePicker("Fecha de Inicio");
        fechaInicio.setValue(LocalDate.now());

        TimePicker horaInicio = new TimePicker("Hora de Inicio");
        TimePicker horaFin = new TimePicker("Hora de Fin");

        TextField nombreAuditor = new TextField("Nombre del Auditor");
        nombreAuditor.setValue("Rocío Del Carmen Diaz Sarmiento");
        nombreAuditor.setWidthFull();

        MemoryBuffer buffer = new MemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes(".xlsx");

        Button importBtn = new Button("Importar y Continuar", e -> {
            try {
                if (nombreAuditoria.isEmpty()) {
                    Notification.show("Por favor asigne un nombre a la auditoría", 3000, Notification.Position.MIDDLE);
                    return;
                }
                if (buffer.getInputStream() == null || buffer.getInputStream().available() == 0) {
                    Notification.show("Por favor suba un archivo antes de importar", 3000, Notification.Position.MIDDLE);
                    return;
                }

                SesionAuditoria sesion = new SesionAuditoria();
                sesion.setNombreAuditoria(nombreAuditoria.getValue());
                sesion.setFechaInicio(fechaInicio.getValue());
                sesion.setHoraInicio(horaInicio.getValue());
                sesion.setHoraFin(horaFin.getValue());
                sesion.setNombreAuditor(nombreAuditor.getValue());
                sesion.setEstado(com.rafaeldiaz.herramientaauditoriacod113.domain.enums.EstadoRevision.BORRADOR);
                
                // Guardar la sesión antes de la importación
                sesion = sesionRepository.save(sesion);
                
                if (sesion.getId() == null) {
                    throw new RuntimeException("Fallo al persistir la sesión: el ID sigue siendo nulo");
                }

                Map<String, Integer> resumen = importService.importarExcel(buffer.getInputStream(), sesion);
                int total = resumen.values().stream().mapToInt(Integer::intValue).sum();
                
                if (total == 0) {
                    Notification.show("No se encontraron registros válidos (Evento 113) en el archivo.", 5000, Notification.Position.MIDDLE);
                } else {
                    Notification.show("Importados " + total + " casos con éxito.");
                    getUI().ifPresent(ui -> ui.navigate(SeleccionarPacientesView.class));
                }
            } catch (Exception ex) {
                ex.printStackTrace(); // Log en consola
                Notification.show("Error en la importación: " + ex.getMessage(), 10000, Notification.Position.MIDDLE);
            }
        });

        add(nombreAuditoria, new HorizontalLayout(fechaInicio, horaInicio, horaFin), nombreAuditor, upload, importBtn);
    }
}
