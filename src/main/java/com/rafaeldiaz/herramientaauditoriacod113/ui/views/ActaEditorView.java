package com.rafaeldiaz.herramientaauditoriacod113.ui.views;

import com.rafaeldiaz.herramientaauditoriacod113.domain.ActaReunion;
import com.rafaeldiaz.herramientaauditoriacod113.domain.CasoSivigila;
import com.rafaeldiaz.herramientaauditoriacod113.domain.RevisionHC;
import com.rafaeldiaz.herramientaauditoriacod113.domain.SesionAuditoria;
import com.rafaeldiaz.herramientaauditoriacod113.service.ActaReunionService;
import com.rafaeldiaz.herramientaauditoriacod113.ui.MainLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;

import java.util.List;

@PageTitle("Paso 5: Editar Acta | Auditoría DNT")
@Route(value = "acta", layout = MainLayout.class)
public class ActaEditorView extends VerticalLayout {

    private final ActaReunionService actaService;
    private ActaReunion actaActual;
    private SesionAuditoria sesionActual;

    public ActaEditorView(ActaReunionService actaService) {
        this.actaService = actaService;
        setSpacing(true);
        setPadding(true);

        UI ui = UI.getCurrent();
        if (ui != null && ui.getSession() != null) {
            VaadinSession session = ui.getSession();
            // Necesitamos la sesión actual. En RevisionHCEditorView podríamos haberla guardado o recuperarla de la revisión.
            RevisionHC revision = (RevisionHC) session.getAttribute("revisionActual");
            if (revision != null) {
                sesionActual = revision.getSesion();
            }
        }

        if (sesionActual == null) {
            add(new Span("No hay una sesión de auditoría activa."));
            return;
        }

        actaActual = actaService.obtenerOCrearActa(sesionActual);

        add(new H2("Paso 5: Revisión y Edición del Acta de Reunión"));

        // Campos básicos del acta
        IntegerField numActa = new IntegerField("Número de Acta");
        numActa.setValue(actaActual.getNumeroActa());
        
        DatePicker fecha = new DatePicker("Fecha");
        fecha.setValue(actaActual.getFecha());
        
        TimePicker horaIni = new TimePicker("Hora Inicio");
        horaIni.setValue(actaActual.getHoraInicio());
        
        TimePicker horaFin = new TimePicker("Hora Fin");
        horaFin.setValue(actaActual.getHoraFin());
        
        TextField lugar = new TextField("Lugar (IPS)");
        lugar.setValue(actaActual.getLugar() != null ? actaActual.getLugar() : "");
        lugar.setWidthFull();

        add(new HorizontalLayout(numActa, fecha, horaIni, horaFin), lugar);

        // Secciones de texto
        TextArea conclusiones = new TextArea("Desarrollo de la Reunión / Conclusiones");
        conclusiones.setValue(actaActual.getTextoConclusiones());
        conclusiones.setWidthFull();
        conclusiones.setMinHeight("200px");

        TextArea planMejora = new TextArea("Plan de Mejora");
        planMejora.setValue(actaActual.getTextoPlanMejora());
        planMejora.setWidthFull();

        TextArea compromisos = new TextArea("Compromisos");
        compromisos.setValue(actaActual.getTextoCompromisos());
        compromisos.setWidthFull();

        add(conclusiones, planMejora, compromisos);

        // Tabla de pacientes auditados (resumen)
        add(new H2("Pacientes Auditados en esta Sesión"));
        Grid<RevisionHC> gridPacientes = new Grid<>(RevisionHC.class);
        gridPacientes.setColumns("id");
        gridPacientes.addColumn(r -> r.getCaso().getNumeroId()).setHeader("Identificación");
        gridPacientes.addColumn(r -> r.getCaso().getPrimerNombre() + " " + r.getCaso().getPrimerApellido()).setHeader("Paciente");
        gridPacientes.addColumn(r -> String.format("%.2f%%", r.getPorcentajeGlobal())).setHeader("% Adherencia");
        gridPacientes.setItems(sesionActual.getRevisiones());
        add(gridPacientes);

        // Fotos
        MemoryBuffer bufferEvidencia = new MemoryBuffer();
        Upload uploadEvidencia = new Upload(bufferEvidencia);
        uploadEvidencia.setUploadButton(new Button("Subir Foto Evidencia"));
        
        MemoryBuffer bufferAsistencia = new MemoryBuffer();
        Upload uploadAsistencia = new Upload(bufferAsistencia);
        uploadAsistencia.setUploadButton(new Button("Subir Foto Asistencia"));

        add(new HorizontalLayout(uploadEvidencia, uploadAsistencia));

        Button approveBtn = new Button("Aprobar Acta y Finalizar", e -> {
            actaActual.setNumeroActa(numActa.getValue());
            actaActual.setFecha(fecha.getValue());
            actaActual.setHoraInicio(horaIni.getValue());
            actaActual.setHoraFin(horaFin.getValue());
            actaActual.setLugar(lugar.getValue());
            actaActual.setTextoConclusiones(conclusiones.getValue());
            actaActual.setTextoPlanMejora(planMejora.getValue());
            actaActual.setTextoCompromisos(compromisos.getValue());
            
            actaService.aprobarActa(actaActual);
            Notification.show("Acta aprobada con éxito");
            
            UI.getCurrent().navigate(ExportarView.class);
        });
        approveBtn.getStyle().set("background-color", "var(--lumo-primary-color)");
        approveBtn.getStyle().set("color", "white");

        add(approveBtn);
    }
}
