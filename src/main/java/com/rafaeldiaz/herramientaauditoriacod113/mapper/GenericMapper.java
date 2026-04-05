package com.rafaeldiaz.herramientaauditoriacod113.mapper;

import com.rafaeldiaz.herramientaauditoriacod113.domain.CasoSivigila;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class GenericMapper implements IPSHCMapper {

    @Override
    public Long getNitIPS() { return 0L; }

    @Override
    public List<ItemRevisionDTO> extraer(Map<Integer, String> textoPorPagina, CasoSivigila caso) {
        return new ArrayList<>(); // Retorna lista vacía para ser llenada manualmente
    }
}
