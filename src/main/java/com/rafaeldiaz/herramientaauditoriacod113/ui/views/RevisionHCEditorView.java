package com.rafaeldiaz.herramientaauditoriacod113.ui.views;

import com.rafaeldiaz.herramientaauditoriacod113.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@PageTitle("Paso 4: Revisar FRHCDNT | Auditoría DNT")
@Route(value = "revision", layout = MainLayout.class)
public class RevisionHCEditorView extends VerticalLayout {

    public RevisionHCEditorView() {
        add(new H2("Paso 4: Revisión del Formulario FRHCDNT"));
        
        Button approveBtn = new Button("Aprobar y Siguiente", e -> {
            getUI().ifPresent(ui -> ui.navigate(ActaEditorView.class));
        });

        add(approveBtn);
    }
}
