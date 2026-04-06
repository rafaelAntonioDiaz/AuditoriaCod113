package com.rafaeldiaz.herramientaauditoriacod113.ui.views;

import com.rafaeldiaz.herramientaauditoriacod113.domain.CasoSivigila;
import com.rafaeldiaz.herramientaauditoriacod113.domain.IPS;
import com.rafaeldiaz.herramientaauditoriacod113.repository.CasoSivigilaRepository;
import com.rafaeldiaz.herramientaauditoriacod113.repository.IPSRepository;
import com.rafaeldiaz.herramientaauditoriacod113.ui.MainLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.Collections;
import java.util.List;

@PageTitle("Paso 2: Seleccionar Pacientes | Auditoría DNT")
@Route(value = "seleccionar", layout = MainLayout.class)
public class SeleccionarPacientesView extends VerticalLayout {

    private final CasoSivigilaRepository casoRepository;
    private final IPSRepository ipsRepository;
    private final Grid<CasoSivigila> grid = new Grid<>(CasoSivigila.class);
    private final ComboBox<IPS> ipsComboBox = new ComboBox<>("Seleccione la IPS a Auditar");

    public SeleccionarPacientesView(CasoSivigilaRepository casoRepository, IPSRepository ipsRepository) {
        this.casoRepository = casoRepository;
        this.ipsRepository = ipsRepository;

        add(new H2("Paso 2: Seleccionar Pacientes por IPS"));

        // Configuración ComboBox IPS
        ipsComboBox.setItems(ipsRepository.findAll());
        ipsComboBox.setItemLabelGenerator(IPS::getNombre);
        ipsComboBox.setWidth("400px");
        ipsComboBox.addValueChangeListener(e -> actualizarPacientes(e.getValue()));

        // Configuración Grid Pacientes
        grid.setColumns("numeroId", "primerNombre", "primerApellido", "tipoManejo");
        grid.addColumn(caso -> caso.getIps() != null ? caso.getIps().getNombre() : "N/A").setHeader("IPS");
        grid.setSelectionMode(Grid.SelectionMode.MULTI);
        grid.setItems(Collections.emptyList()); // Inicialmente vacío

        Button nextBtn = new Button("Iniciar Auditoría", e -> {
            if (!grid.getSelectedItems().isEmpty()) {
                UI ui = UI.getCurrent();
                if (ui != null) {
                    // Guardar seleccionados en la sesión del navegador o pasar como parámetro
                    ui.getSession().setAttribute("pacientesAauditar", grid.getSelectedItems());
                    ui.navigate(AuditarHCView.class);
                }
            }
        });

        add(ipsComboBox, grid, nextBtn);
    }

    private void actualizarPacientes(IPS ips) {
        if (ips != null) {
            grid.setItems(casoRepository.findByIpsNit(ips.getNit()));
        } else {
            grid.setItems(Collections.emptyList());
        }
    }
}
