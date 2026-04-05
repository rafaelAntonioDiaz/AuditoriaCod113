package com.rafaeldiaz.herramientaauditoriacod113.ui.views;

import com.rafaeldiaz.herramientaauditoriacod113.domain.SesionAuditoria;
import com.rafaeldiaz.herramientaauditoriacod113.repository.SesionAuditoriaRepository;
import com.rafaeldiaz.herramientaauditoriacod113.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;

@PageTitle("Inicio | Auditoría DNT")
@Route(value = "", layout = MainLayout.class)
@RouteAlias(value = "inicio", layout = MainLayout.class)
public class InicioView extends VerticalLayout {

    public InicioView(SesionAuditoriaRepository repository) {
        Grid<SesionAuditoria> grid = new Grid<>(SesionAuditoria.class);
        grid.setColumns("nombreAuditoria", "fechaInicio", "estado");
        grid.setItems(repository.findAll());

        Button newAudit = new Button("Nueva Auditoría", e -> getUI().ifPresent(ui -> ui.navigate(ImportarReporteView.class)));
        
        add(newAudit, grid);
    }
}
