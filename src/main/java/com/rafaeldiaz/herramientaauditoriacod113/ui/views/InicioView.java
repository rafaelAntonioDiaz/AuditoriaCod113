package com.rafaeldiaz.herramientaauditoriacod113.ui.views;

import com.rafaeldiaz.herramientaauditoriacod113.domain.SesionAuditoria;
import com.rafaeldiaz.herramientaauditoriacod113.repository.SesionAuditoriaRepository;
import com.rafaeldiaz.herramientaauditoriacod113.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;

@PageTitle("Inicio | Auditoría DNT")
@Route(value = "", layout = MainLayout.class)
@RouteAlias(value = "inicio", layout = MainLayout.class)
public class InicioView extends VerticalLayout {

    public InicioView(SesionAuditoriaRepository sesionRepository) {
        setSpacing(true);
        setPadding(true);

        add(new H2("Gestión de Auditorías DNT"));

        Grid<SesionAuditoria> grid = new Grid<>(SesionAuditoria.class);
        grid.setColumns("id", "nombreAuditoria", "fechaInicio", "nombreAuditor", "estado");
        grid.setItems(sesionRepository.findAll());

        Button newAuditoriaBtn = new Button("Nueva Auditoría", e -> {
            getUI().ifPresent(ui -> ui.navigate(ImportarReporteView.class));
        });
        newAuditoriaBtn.getStyle().set("background-color", "var(--lumo-primary-color)");
        newAuditoriaBtn.getStyle().set("color", "white");

        add(newAuditoriaBtn, grid);
    }
}
