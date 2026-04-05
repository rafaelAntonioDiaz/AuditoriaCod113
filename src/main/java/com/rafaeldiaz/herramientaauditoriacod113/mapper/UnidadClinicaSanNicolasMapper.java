package com.rafaeldiaz.herramientaauditoriacod113.mapper;

import com.rafaeldiaz.herramientaauditoriacod113.domain.CasoSivigila;
import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.EstadoItem;
import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.TipoManejo;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class UnidadClinicaSanNicolasMapper implements IPSHCMapper {

    @Override
    public Long getNitIPS() { return 900064250L; }

    @Override
    public List<ItemRevisionDTO> extraer(Map<Integer, String> textoPorPagina, CasoSivigila caso) {
        String textoCompleto = String.join("\n", textoPorPagina.values());
        List<ItemRevisionDTO> items = new ArrayList<>();

        // Ítem 1: Peso al nacer
        String pesoNacer = extraerConPatrones(textoCompleto, "(?i)peso al (na[cs]er|nacimiento)[:\\s]*([\\d\\.]+)", 2);
        items.add(new ItemRevisionDTO("1", pesoNacer != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, pesoNacer));

        // Ítem 28: Prueba de apetito
        String apetito = extraerConPatrones(textoCompleto, "(?i)prueba\\s*de\\s*apetito[:\\s]*([^\\n]{1,100})", 1);
        items.add(new ItemRevisionDTO("28", apetito != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, apetito));

        // Ítem 37: Ambulatorio (ejemplo)
        if (caso.getTipoManejo() == TipoManejo.AMBULATORIO) {
            items.add(new ItemRevisionDTO("37", textoCompleto.contains("ANTIBIOTICO") ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        } else {
            items.add(new ItemRevisionDTO("37", EstadoItem.NA, null));
        }

        // Ítem 50: Hospitalario (ejemplo)
        if (caso.getTipoManejo() == TipoManejo.HOSPITALARIO) {
            items.add(new ItemRevisionDTO("50", textoCompleto.contains("ESTABILIZACION") ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        } else {
            items.add(new ItemRevisionDTO("50", EstadoItem.NA, null));
        }

        return items;
    }

    private String extraerConPatrones(String texto, String patron, int grupo) {
        Pattern p = Pattern.compile(patron, Pattern.MULTILINE);
        Matcher m = p.matcher(texto);
        if (m.find()) {
            return grupo == 0 ? m.group(0).trim() :
                   (m.groupCount() >= grupo ? m.group(grupo).trim() : null);
        }
        return null;
    }
}
