package com.rafaeldiaz.herramientaauditoriacod113.ui.components;

import com.rafaeldiaz.herramientaauditoriacod113.domain.ItemRevision;
import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.EstadoItem;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;

public class ItemRevisionField extends CustomField<ItemRevision> {

    private final Span codigoLabel = new Span();
    private final Span descripcionLabel = new Span();
    private final ComboBox<EstadoItem> estadoSelect = new ComboBox<>();
    private final TextField infoAdicional = new TextField();
    
    private ItemRevision currentItem;

    public ItemRevisionField(String codigo, String descripcion) {
        setLabel(""); // Quitamos el label por defecto del CustomField
        
        codigoLabel.setText(codigo);
        codigoLabel.setWidth("40px");
        codigoLabel.getStyle().set("font-weight", "bold");
        
        descripcionLabel.setText(descripcion);
        descripcionLabel.setWidth("350px");
        descripcionLabel.getStyle().set("font-size", "var(--lumo-font-size-s)");
        
        estadoSelect.setItems(EstadoItem.values());
        estadoSelect.setWidth("160px");
        estadoSelect.addValueChangeListener(e -> {
            updateStyles(e.getValue());
            fireEvent(new ComponentValueChangeEvent<>(this, this, null, false));
        });
        
        infoAdicional.setPlaceholder("Información adicional...");
        infoAdicional.setWidthFull();
        infoAdicional.addValueChangeListener(e -> fireEvent(new ComponentValueChangeEvent<>(this, this, null, false)));
        
        HorizontalLayout layout = new HorizontalLayout(codigoLabel, descripcionLabel, estadoSelect, infoAdicional);
        layout.setWidthFull();
        layout.setAlignItems(Alignment.CENTER);
        add(layout);
    }

    public void setValue(EstadoItem estado, String info) {
        estadoSelect.setValue(estado);
        infoAdicional.setValue(info != null ? info : "");
        updateStyles(estado);
        if (info != null && info.contains("[IA]")) {
            infoAdicional.getStyle().set("border", "2px solid #3b82f6"); // Borde azul para IA
            infoAdicional.getStyle().set("background-color", "#eff6ff");
        } else {
            infoAdicional.getStyle().remove("border");
            infoAdicional.getStyle().remove("background-color");
        }
    }

    public ItemRevision getItem() {
        return currentItem;
    }

    private void updateStyles(EstadoItem estado) {
        this.getStyle().remove("background-color");
        if (estado == EstadoItem.NO_REGISTRADO) {
            this.getStyle().set("background-color", "#ffe6e6"); // Rojo suave
            estadoSelect.getStyle().set("color", "red");
        } else {
            estadoSelect.getStyle().remove("color");
            if (estado == EstadoItem.SI) {
                this.getStyle().set("background-color", "#e6ffed"); // Verde suave
            } else if (estado == EstadoItem.NO) {
                this.getStyle().set("background-color", "#fff5f5"); // Rojo muy suave
            } else if (estado == EstadoItem.NA) {
                this.getStyle().set("background-color", "#fcf8e3"); // Amarillo suave
            }
        }
    }

    @Override
    protected ItemRevision generateModelValue() {
        if (currentItem != null) {
            currentItem.setEstadoReportadoHC(estadoSelect.getValue());
            currentItem.setInformacionAdicional(infoAdicional.getValue());
            currentItem.setNoRegistrado(estadoSelect.getValue() == EstadoItem.NO_REGISTRADO);
        }
        return currentItem;
    }

    @Override
    protected void setPresentationValue(ItemRevision item) {
        this.currentItem = item;
        if (item != null) {
            estadoSelect.setValue(item.getEstadoReportadoHC());
            String info = item.getInformacionAdicional() != null ? item.getInformacionAdicional() : "";
            infoAdicional.setValue(info);
            updateStyles(item.getEstadoReportadoHC());
            if (info.contains("[IA]")) {
                infoAdicional.getStyle().set("border", "2px solid #3b82f6");
                infoAdicional.getStyle().set("background-color", "#eff6ff");
            }
        }
    }
}
