package com.rafaeldiaz.herramientaauditoriacod113.ui.components;

import com.rafaeldiaz.herramientaauditoriacod113.domain.CasoSivigila;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

public class PacienteCard extends Div {

    public PacienteCard(CasoSivigila caso) {
        getStyle().set("border", "1px solid var(--lumo-contrast-10pct)");
        getStyle().set("border-radius", "var(--lumo-border-radius-m)");
        getStyle().set("padding", "var(--lumo-space-m)");
        getStyle().set("background-color", "var(--lumo-base-color)");
        setWidthFull();

        H3 title = new H3(caso.getPrimerNombre() + " " + (caso.getSegundoNombre() != null ? caso.getSegundoNombre() : "") + 
                           " " + caso.getPrimerApellido() + " " + (caso.getSegundoApellido() != null ? caso.getSegundoApellido() : ""));
        title.getStyle().set("margin-top", "0");
        
        Span idSpan = new Span(caso.getTipoId() + ": " + caso.getNumeroId());
        idSpan.getStyle().set("font-weight", "bold");
        idSpan.getStyle().set("color", "var(--lumo-secondary-text-color)");

        HorizontalLayout mainInfo = new HorizontalLayout(title, idSpan);
        mainInfo.setAlignItems(VerticalLayout.Alignment.BASELINE);
        
        HorizontalLayout details = new HorizontalLayout();
        details.add(new Span("Fecha Nac: " + caso.getFechaNacimiento()));
        details.add(new Span("Sexo: " + caso.getSexo()));
        details.add(new Span("EAPB: " + caso.getEapb()));
        details.add(new Span("Manejo: " + caso.getTipoManejo()));
        details.getStyle().set("font-size", "var(--lumo-font-size-s)");
        details.setSpacing(true);

        HorizontalLayout sivigilaData = new HorizontalLayout();
        sivigilaData.add(new Span("Peso: " + caso.getPesoActual()));
        sivigilaData.add(new Span("Talla: " + caso.getTallaActual()));
        sivigilaData.add(new Span("PB: " + caso.getPerimetroBraquial()));
        sivigilaData.add(new Span("Z-Score P/T: " + caso.getZscorePT()));
        sivigilaData.add(new Span("Edema: " + (caso.getEdema() != null && caso.getEdema() == 1 ? "Sí" : "No")));
        sivigilaData.getStyle().set("font-size", "var(--lumo-font-size-s)");
        sivigilaData.getStyle().set("color", "var(--lumo-primary-text-color)");
        sivigilaData.setSpacing(true);

        VerticalLayout layout = new VerticalLayout(mainInfo, details, sivigilaData);
        layout.setPadding(false);
        layout.setSpacing(false);
        add(layout);
    }
}
