package com.rafaeldiaz.herramientaauditoriacod113.mapper;

import com.rafaeldiaz.herramientaauditoriacod113.domain.CasoSivigila;
import com.rafaeldiaz.herramientaauditoriacod113.service.OllamaExtractionService;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Component
public class GenericMapper implements IPSHCMapper {

    private final OllamaExtractionService ollamaService;

    public GenericMapper(OllamaExtractionService ollamaService) {
        this.ollamaService = ollamaService;
    }

    @Override
    public Long getNitIPS() { return 0L; }

    @Override
    public List<ItemRevisionDTO> extraer(Map<Integer, String> textoPorPagina, CasoSivigila caso) {
        String textoCompleto = String.join("\n", textoPorPagina.values());
        
        // El GenericMapper ahora usa IA para intentar extraer lo que pueda
        // Generamos lista de códigos de ítems (1-71)
        List<String> codigos = IntStream.rangeClosed(1, 71)
                .mapToObj(String::valueOf)
                .collect(Collectors.toList());
        
        return ollamaService.extraerItemsNarrativos(textoCompleto, caso, codigos);
    }
}
