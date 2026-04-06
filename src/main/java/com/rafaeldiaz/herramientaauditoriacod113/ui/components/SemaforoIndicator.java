package com.rafaeldiaz.herramientaauditoriacod113.ui.components;

import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.Semaforo;
import com.vaadin.flow.component.html.Span;

public class SemaforoIndicator extends Span {

    public SemaforoIndicator() {
        getStyle().set("padding", "5px 10px");
        getStyle().set("border-radius", "12px");
        getStyle().set("color", "white");
        getStyle().set("font-weight", "bold");
    }

    public void setSemaforo(Semaforo semaforo) {
        if (semaforo == null) {
            setText("N/A");
            getStyle().set("background-color", "gray");
            return;
        }
        
        setText(semaforo.name());
        switch (semaforo) {
            case BUENO -> getStyle().set("background-color", "#28a745"); // Verde
            case REGULAR -> getStyle().set("background-color", "#ffc107"); // Amarillo
            case MALO -> getStyle().set("background-color", "#dc3545"); // Rojo
        }
    }
}
