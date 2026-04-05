package com.rafaeldiaz.herramientaauditoriacod113.ui.views;

import com.rafaeldiaz.herramientaauditoriacod113.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@PageTitle("Paso 5: Editar Acta | Auditoría DNT")
@Route(value = "acta", layout = MainLayout.class)
public class ActaEditorView extends VerticalLayout {

    public ActaEditorView() {
        add(new H2("Paso 5: Revisión y Edición del Acta"));
        
        Button exportBtn = new Button("Finalizar y Exportar", e -> {
            getUI().ifPresent(ui -> ui.navigate(ExportarView.class));
        });

        add(exportBtn);
    }
}
