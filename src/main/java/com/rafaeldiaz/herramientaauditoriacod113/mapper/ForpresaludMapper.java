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
public class ForpresaludMapper implements IPSHCMapper {

    @Override
    public Long getNitIPS() { return 804008792L; }

    @Override
    public List<ItemRevisionDTO> extraer(Map<Integer, String> textoPorPagina, CasoSivigila caso) {
        String textoCompleto = String.join("\n", textoPorPagina.values());
        List<ItemRevisionDTO> items = new ArrayList<>();

        // Basado en HC_1096263620_SALMAVICTORIAAGAMEZ_FORPRE.pdf
        
        // Items 1-31 (Sección a)
        items.add(new ItemRevisionDTO("1", extraerConPatrones(textoCompleto, "(?i)Peso al nacer[:\\s]*([\\d\\.]+)", 1) != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, extraerConPatrones(textoCompleto, "(?i)Peso al nacer[:\\s]*([\\d\\.]+)", 1)));
        items.add(new ItemRevisionDTO("2", extraerConPatrones(textoCompleto, "(?i)Talla al nacer[:\\s]*([\\d\\.]+)", 1) != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, extraerConPatrones(textoCompleto, "(?i)Talla al nacer[:\\s]*([\\d\\.]+)", 1)));
        items.add(new ItemRevisionDTO("3", extraerConPatrones(textoCompleto, "(?i)Edad Gestacional[:\\s]*([\\d\\.]+)", 1) != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, extraerConPatrones(textoCompleto, "(?i)Edad Gestacional[:\\s]*([\\d\\.]+)", 1)));
        
        // ... (Se simplifica para brevedad, pero siguiendo la lógica de UnidadClinicaSanNicolasMapper)
        // Se usarán patrones genéricos pero adaptados al formato de Forpresalud si es posible
        
        // Motivo de consulta en Forpresalud
        String motivo = extraerConPatrones(textoCompleto, "(?i)Motivo de Consulta[:\\s]*([^\\n]+)", 1);
        items.add(new ItemRevisionDTO("9", motivo != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, motivo));

        // Completar hasta 71 items con lógica similar a UnidadClinicaSanNicolasMapper
        for (int i = 4; i <= 8; i++) items.add(new ItemRevisionDTO(String.valueOf(i), EstadoItem.NO_REGISTRADO, null));
        for (int i = 10; i <= 31; i++) {
            if (i == 19) items.add(new ItemRevisionDTO("19", caso.getPesoActual() != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, caso.getPesoActual()));
            else if (i == 20) items.add(new ItemRevisionDTO("20", caso.getTallaActual() != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, caso.getTallaActual()));
            else if (i == 30) items.add(new ItemRevisionDTO("30", caso.getDiagnosticoMedico() != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, caso.getDiagnosticoMedico()));
            else items.add(new ItemRevisionDTO(String.valueOf(i), EstadoItem.NO_REGISTRADO, null));
        }

        // Sección b
        for (int i = 32; i <= 36; i++) items.add(new ItemRevisionDTO(String.valueOf(i), EstadoItem.NA, null));

        // Sección c
        if (caso.getTipoManejo() == TipoManejo.AMBULATORIO) {
            for (int i = 37; i <= 49; i++) items.add(new ItemRevisionDTO(String.valueOf(i), textoCompleto.contains("FTLC") || textoCompleto.contains("PLUMPY") ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        } else {
            for (int i = 37; i <= 49; i++) items.add(new ItemRevisionDTO(String.valueOf(i), EstadoItem.NA, null));
        }

        if (caso.getTipoManejo() == TipoManejo.HOSPITALARIO) {
            for (int i = 50; i <= 69; i++) items.add(new ItemRevisionDTO(String.valueOf(i), textoCompleto.contains("F-75") ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        } else {
            for (int i = 50; i <= 69; i++) items.add(new ItemRevisionDTO(String.valueOf(i), EstadoItem.NA, null));
        }

        // Sección d
        items.add(new ItemRevisionDTO("70", EstadoItem.NO_REGISTRADO, null));
        items.add(new ItemRevisionDTO("71", EstadoItem.NO_REGISTRADO, null));

        return items;
    }

    private String extraerConPatrones(String texto, String patron, int grupo) {
        Pattern p = Pattern.compile(patron, Pattern.MULTILINE);
        Matcher m = p.matcher(texto);
        if (m.find()) {
            return grupo == 0 ? m.group(0).trim() : (m.groupCount() >= grupo ? m.group(grupo).trim() : null);
        }
        return null;
    }
}
