package com.rafaeldiaz.herramientaauditoriacod113.ui.views;

import com.rafaeldiaz.herramientaauditoriacod113.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@PageTitle("Paso 6: Exportar ZIP | Auditoría DNT")
@Route(value = "exportar", layout = MainLayout.class)
public class ExportarView extends VerticalLayout {

    public ExportarView() {
        add(new H2("Paso 6: Generar y Descargar Resultados"));
        
        Button downloadBtn = new Button("Generar y Descargar ZIP");
        downloadBtn.getElement().getThemeList().add("primary");

        add(downloadBtn);
    }
}
