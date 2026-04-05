package com.rafaeldiaz.herramientaauditoriacod113.mapper;

import com.rafaeldiaz.herramientaauditoriacod113.domain.CasoSivigila;
import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.EstadoItem;
import java.util.List;
import java.util.Map;

public interface IPSHCMapper {

    /** NIT de la IPS que este mapper atiende */
    Long getNitIPS();

    /**
     * Extrae los valores de los ítems del FRHCDNT del texto de la HC.
     */
    List<ItemRevisionDTO> extraer(Map<Integer, String> textoPorPagina, CasoSivigila caso);

    record ItemRevisionDTO(
        String codigoItem,
        EstadoItem estado,
        String informacionAdicional
    ) {}
}
