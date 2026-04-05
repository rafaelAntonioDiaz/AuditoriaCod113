package com.rafaeldiaz.herramientaauditoriacod113.ui.views;

import com.rafaeldiaz.herramientaauditoriacod113.domain.CasoSivigila;
import com.rafaeldiaz.herramientaauditoriacod113.repository.CasoSivigilaRepository;
import com.rafaeldiaz.herramientaauditoriacod113.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@PageTitle("Paso 2: Seleccionar Pacientes | Auditoría DNT")
@Route(value = "seleccionar", layout = MainLayout.class)
public class SeleccionarPacientesView extends VerticalLayout {

    public SeleccionarPacientesView(CasoSivigilaRepository repository) {
        add(new H2("Paso 2: Seleccionar Pacientes para Auditar"));

        Grid<CasoSivigila> grid = new Grid<>(CasoSivigila.class);
        grid.setColumns("numeroId", "primerNombre", "primerApellido", "ips.nombre", "tipoManejo");
        grid.setSelectionMode(Grid.SelectionMode.MULTI);
        grid.setItems(repository.findAll());

        Button nextBtn = new Button("Iniciar Auditoría", e -> {
            if (!grid.getSelectedItems().isEmpty()) {
                getUI().ifPresent(ui -> ui.navigate(AuditarHCView.class));
            }
        });

        add(grid, nextBtn);
    }
}
