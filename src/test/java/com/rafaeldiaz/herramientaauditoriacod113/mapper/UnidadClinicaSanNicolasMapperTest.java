package com.rafaeldiaz.herramientaauditoriacod113.mapper;

import com.rafaeldiaz.herramientaauditoriacod113.domain.CasoSivigila;
import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.EstadoItem;
import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.TipoManejo;
import com.rafaeldiaz.herramientaauditoriacod113.mapper.IPSHCMapper.ItemRevisionDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class UnidadClinicaSanNicolasMapperTest {

    private UnidadClinicaSanNicolasMapper mapper;
    private CasoSivigila caso;

    @BeforeEach
    void setUp() {
        mapper = new UnidadClinicaSanNicolasMapper();
        caso = new CasoSivigila();
        caso.setTipoManejo(TipoManejo.HOSPITALARIO);
    }

    @Test
    void testExtraerPesoNacer_encontrado() {
        Map<Integer, String> texto = new HashMap<>();
        texto.put(1, "PESO AL NACER: 3200 GRAMOS");
        
        List<ItemRevisionDTO> items = mapper.extraer(texto, caso);
        
        ItemRevisionDTO pesoItem = findItem(items, "1");
        assertNotNull(pesoItem);
        assertEquals(EstadoItem.SI, pesoItem.estado());
        assertEquals("3200", pesoItem.informacionAdicional());
    }

    @Test
    void testExtraerPesoNacer_noRegistrado() {
        Map<Integer, String> texto = new HashMap<>();
        texto.put(1, "ANTECEDENTES SIN IMPORTANCIA");
        
        List<ItemRevisionDTO> items = mapper.extraer(texto, caso);
        
        ItemRevisionDTO pesoItem = findItem(items, "1");
        assertEquals(EstadoItem.NO_REGISTRADO, pesoItem.estado());
    }

    @Test
    void testItemsHospitalario_cuandoTipoManejoHospitalario() {
        Map<Integer, String> texto = new HashMap<>();
        texto.put(1, "FASE DE ESTABILIZACION INICIADA");
        
        List<ItemRevisionDTO> items = mapper.extraer(texto, caso);
        
        // Ítem 50 es de la sección hospitalaria
        ItemRevisionDTO item50 = findItem(items, "50");
        assertEquals(EstadoItem.SI, item50.estado());
        
        // Ítem 37 es de la sección ambulatoria, debe ser NA
        ItemRevisionDTO item37 = findItem(items, "37");
        assertEquals(EstadoItem.NA, item37.estado());
    }

    @Test
    void testExtraerPruebaApetito_positiva() {
        Map<Integer, String> texto = new HashMap<>();
        texto.put(1, "PRUEBA DE APETITO: PACIENTE TOLERA ADECUADAMENTE");
        
        List<ItemRevisionDTO> items = mapper.extraer(texto, caso);
        
        ItemRevisionDTO item28 = findItem(items, "28");
        assertEquals(EstadoItem.SI, item28.estado());
        assertTrue(item28.informacionAdicional().contains("PACIENTE TOLERA"));
    }

    private ItemRevisionDTO findItem(List<ItemRevisionDTO> items, String codigo) {
        return items.stream()
                .filter(i -> i.codigoItem().equals(codigo))
                .findFirst()
                .orElse(null);
    }
}
