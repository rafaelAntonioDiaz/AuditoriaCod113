package com.rafaeldiaz.herramientaauditoriacod113.service;

import com.rafaeldiaz.herramientaauditoriacod113.domain.ItemRevision;
import com.rafaeldiaz.herramientaauditoriacod113.domain.RevisionHC;
import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.EstadoItem;
import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.Semaforo;
import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.TipoManejo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FRHCDNTCalculatorServiceTest {

    private FRHCDNTCalculatorService calculatorService;

    @BeforeEach
    void setUp() {
        calculatorService = new FRHCDNTCalculatorService();
        // No llamamos a init() para evitar errores de carga de archivos CSV inexistentes en este paso
    }

    @Test
    void testCalculoPorcentajeSeccionA() {
        RevisionHC revision = new RevisionHC();
        List<ItemRevision> items = new ArrayList<>();
        
        // Sección A: 1-31. Vamos a crear 10 items, 8 SI, 2 NO.
        for (int i = 1; i <= 8; i++) {
            items.add(createItem(String.valueOf(i), EstadoItem.SI));
        }
        for (int i = 9; i <= 10; i++) {
            items.add(createItem(String.valueOf(i), EstadoItem.NO));
        }
        // Un ítem NA que no debe contar
        items.add(createItem("11", EstadoItem.NA));
        
        revision.setItems(items);
        calculatorService.calcularTotalesYSemaforo(revision);
        
        assertEquals(80.0, revision.getPorcentajeA(), 0.01);
    }

    @Test
    void testSemaforoMalo_porcentajeMenor70() {
        RevisionHC revision = new RevisionHC();
        List<ItemRevision> items = new ArrayList<>();
        
        // 60% en sección A
        items.add(createItem("1", EstadoItem.SI));
        items.add(createItem("2", EstadoItem.SI));
        items.add(createItem("3", EstadoItem.SI));
        items.add(createItem("4", EstadoItem.NO));
        items.add(createItem("5", EstadoItem.NO));
        
        revision.setItems(items);
        calculatorService.calcularTotalesYSemaforo(revision);
        
        assertEquals(60.0, revision.getPorcentajeGlobal(), 0.01);
        assertEquals(Semaforo.MALO, revision.getSemaforo());
    }

    @Test
    void testSemaforoRegular_70a80() {
        RevisionHC revision = new RevisionHC();
        List<ItemRevision> items = new ArrayList<>();
        
        // 75%
        items.add(createItem("1", EstadoItem.SI));
        items.add(createItem("2", EstadoItem.SI));
        items.add(createItem("3", EstadoItem.SI));
        items.add(createItem("4", EstadoItem.NO));
        
        revision.setItems(items);
        calculatorService.calcularTotalesYSemaforo(revision);
        
        assertEquals(75.0, revision.getPorcentajeGlobal(), 0.01);
        assertEquals(Semaforo.REGULAR, revision.getSemaforo());
    }

    @Test
    void testSemaforoBueno_mayor80() {
        RevisionHC revision = new RevisionHC();
        List<ItemRevision> items = new ArrayList<>();
        
        // 100%
        items.add(createItem("1", EstadoItem.SI));
        
        revision.setItems(items);
        calculatorService.calcularTotalesYSemaforo(revision);
        
        assertEquals(100.0, revision.getPorcentajeGlobal(), 0.01);
        assertEquals(Semaforo.BUENO, revision.getSemaforo());
    }

    @Test
    void testCalculoGlobal_soloSeccionesConDatos() {
        RevisionHC revision = new RevisionHC();
        revision.setTipoManejo(TipoManejo.AMBULATORIO);
        List<ItemRevision> items = new ArrayList<>();
        
        // Sección A: 100% (item 1)
        items.add(createItem("1", EstadoItem.SI));
        // Sección B: 0% (item 32)
        items.add(createItem("32", EstadoItem.NO));
        // C y D vacíos
        
        revision.setItems(items);
        calculatorService.calcularTotalesYSemaforo(revision);
        
        // (100 + 0) / 2 = 50
        assertEquals(50.0, revision.getPorcentajeGlobal(), 0.01);
    }

    @Test
    void testCalculoPorcentajeSeccion_ConNoRegistrado() {
        RevisionHC revision = new RevisionHC();
        revision.setTipoManejo(TipoManejo.AMBULATORIO);
        List<ItemRevision> items = new ArrayList<>();
        
        // Sección A: 1-31.
        // 5 SI, 3 NO, 2 NO_REGISTRADO. Total evaluados debe ser 10.
        // Porcentaje: (5/10) * 100 = 50%
        for (int i = 1; i <= 5; i++) items.add(createItem(String.valueOf(i), EstadoItem.SI));
        for (int i = 6; i <= 8; i++) items.add(createItem(String.valueOf(i), EstadoItem.NO));
        for (int i = 9; i <= 10; i++) items.add(createItem(String.valueOf(i), EstadoItem.NO_REGISTRADO));
        
        revision.setItems(items);
        calculatorService.calcularTotalesYSemaforo(revision);
        
        assertEquals(50.0, revision.getPorcentajeA(), 0.01, "El porcentaje de la sección A debe ser 50%");
    }

    private ItemRevision createItem(String codigo, EstadoItem estado) {
        ItemRevision item = new ItemRevision();
        item.setCodigoItem(codigo);
        item.setEstadoReportadoHC(estado);
        return item;
    }
}
