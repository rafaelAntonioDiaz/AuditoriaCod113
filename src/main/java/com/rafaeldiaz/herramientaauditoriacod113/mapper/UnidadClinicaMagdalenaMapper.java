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
public class UnidadClinicaMagdalenaMapper implements IPSHCMapper {

    @Override
    public Long getNitIPS() { return 8000380243L; }

    @Override
    public List<ItemRevisionDTO> extraer(Map<Integer, String> textoPorPagina, CasoSivigila caso) {
        String textoCompleto = String.join("\n", textoPorPagina.values());
        List<ItemRevisionDTO> items = new ArrayList<>();

        // === SECCIÓN a: Criterios para la definición del caso ===
        
        // Ítem 1: Peso al nacer
        String pesoNacer = extraerConPatrones(textoCompleto, "(?i)peso al nacer[:\\s]*([\\d\\.\\,]+)", 1);
        items.add(new ItemRevisionDTO("1", pesoNacer != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, pesoNacer));

        // Ítem 2: Talla al nacer
        String tallaNacer = extraerConPatrones(textoCompleto, "(?i)talla al nacer[:\\s]*([\\d\\.\\,]+)", 1);
        items.add(new ItemRevisionDTO("2", tallaNacer != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, tallaNacer));

        // Ítem 3: Semanas de gestación
        String semGes = extraerConPatrones(textoCompleto, "(?i)edad gestacional[:\\s]*(\\d+)", 1);
        if (semGes == null) semGes = extraerConPatrones(textoCompleto, "(?i)(\\d+)\\s*semanas\\s*de\\s*gestaci", 1);
        items.add(new ItemRevisionDTO("3", semGes != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, semGes));

        // Ítem 4: Complicaciones parto
        items.add(new ItemRevisionDTO("4", EstadoItem.NO_REGISTRADO, null));

        // Ítem 5: Discapacidad
        items.add(new ItemRevisionDTO("5", EstadoItem.NO_REGISTRADO, null));

        // Ítem 6 y 7: Lactancia Materna
        boolean lm = textoCompleto.toUpperCase().contains("LACTANCIA MATERNA");
        items.add(new ItemRevisionDTO("6", lm ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, lm ? "Sí" : null));
        items.add(new ItemRevisionDTO("7", EstadoItem.NO_REGISTRADO, null));

        // Ítem 8: Servicio
        String servicio = "PEDIATRIA"; // Por defecto en el ejemplo
        if (textoCompleto.toUpperCase().contains("URGENCIAS")) servicio = "URGENCIAS";
        items.add(new ItemRevisionDTO("8", EstadoItem.SI, servicio));

        // Ítem 9: Motivo de consulta
        String motivo = extraerConPatrones(textoCompleto, "(?i)Motivo Consulta[:\\s]*([^\\n]+)", 1);
        if (motivo == null) motivo = extraerConPatrones(textoCompleto, "(?i)MOTIVO DE CONSULTA\\s*:\\s*([^\\n]+)", 1);
        items.add(new ItemRevisionDTO("9", motivo != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, motivo));

        // Ítem 10: Fecha ingreso
        String fechaIng = extraerConPatrones(textoCompleto, "(\\d{4}-\\d{2}-\\d{2})\\s*\\d{2}:\\d{2}", 1);
        if (fechaIng == null) fechaIng = extraerConPatrones(textoCompleto, "Fecha:\\s*(\\d+/\\d+/\\d+)", 1);
        items.add(new ItemRevisionDTO("10", fechaIng != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, fechaIng));

        // Ítem 11: Fecha egreso
        items.add(new ItemRevisionDTO("11", EstadoItem.NO_REGISTRADO, null));

        // Ítem 12-14: Alimentación
        boolean diagAlim = textoCompleto.toUpperCase().contains("DIETA");
        items.add(new ItemRevisionDTO("12", diagAlim ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        items.add(new ItemRevisionDTO("13", diagAlim ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        items.add(new ItemRevisionDTO("14", EstadoItem.NO_REGISTRADO, null));

        // Ítem 15-18
        items.add(new ItemRevisionDTO("15", lm ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        items.add(new ItemRevisionDTO("16", EstadoItem.NO_REGISTRADO, null));
        items.add(new ItemRevisionDTO("17", EstadoItem.NO_REGISTRADO, null));
        items.add(new ItemRevisionDTO("18", EstadoItem.NO_REGISTRADO, null));

        // Ítem 19: Peso
        String pesoVal = extraerConPatrones(textoCompleto, "(?i)PESO\\(Kg\\)\\s*([\\d\\,]+)", 1);
        if (pesoVal == null) pesoVal = extraerConPatrones(textoCompleto, "(?i)peso\\s*([\\d\\,]+)\\s*kg", 1);
        items.add(new ItemRevisionDTO("19", pesoVal != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, pesoVal));

        // Ítem 20: Talla
        String tallaVal = extraerConPatrones(textoCompleto, "(?i)TALLA\\(Cm\\)\\s*([\\d\\,]+)", 1);
        items.add(new ItemRevisionDTO("20", tallaVal != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, tallaVal));

        // Ítem 21: PB
        items.add(new ItemRevisionDTO("21", EstadoItem.NO_REGISTRADO, null));

        // Ítem 22: Clasificación antropométrica
        String clasif = extraerConPatrones(textoCompleto, "(?i)(desnutrici[oó]n[^\\n]+)", 1);
        items.add(new ItemRevisionDTO("22", clasif != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, clasif));

        // Ítem 23-24: Coincidencia
        items.add(new ItemRevisionDTO("23", caso.getZscorePT() != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, caso.getZscorePT()));
        items.add(new ItemRevisionDTO("24", EstadoItem.SI, null));

        // Ítem 25: Otros signos
        items.add(new ItemRevisionDTO("25", EstadoItem.NO_REGISTRADO, null));

        // Ítem 26-27: Edema
        boolean edemaNeg = textoCompleto.toUpperCase().contains("SIN EDEMA");
        items.add(new ItemRevisionDTO("26", edemaNeg ? EstadoItem.SI : (textoCompleto.toUpperCase().contains("EDEMA") ? EstadoItem.SI : EstadoItem.NO_REGISTRADO), edemaNeg ? "No presenta" : null));
        items.add(new ItemRevisionDTO("27", edemaNeg ? EstadoItem.NA : EstadoItem.NO_REGISTRADO, null));

        // Ítem 28-31
        items.add(new ItemRevisionDTO("28", EstadoItem.NO_REGISTRADO, null));
        items.add(new ItemRevisionDTO("29", EstadoItem.NO_REGISTRADO, null));
        items.add(new ItemRevisionDTO("30", clasif != null ? EstadoItem.SI : (caso.getDiagnosticoMedico() != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO), clasif != null ? clasif : caso.getDiagnosticoMedico()));
        items.add(new ItemRevisionDTO("31", textoCompleto.contains("SIVIGILA") ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // SECCIÓN b
        for (int i = 32; i <= 36; i++) items.add(new ItemRevisionDTO(String.valueOf(i), EstadoItem.NA, null));

        // SECCIÓN c.a / c.b
        if (caso.getTipoManejo() == TipoManejo.AMBULATORIO) {
            for (int i = 37; i <= 49; i++) items.add(new ItemRevisionDTO(String.valueOf(i), EstadoItem.NO_REGISTRADO, null));
            for (int i = 50; i <= 69; i++) items.add(new ItemRevisionDTO(String.valueOf(i), EstadoItem.NA, null));
        } else {
            for (int i = 37; i <= 49; i++) items.add(new ItemRevisionDTO(String.valueOf(i), EstadoItem.NA, null));
            
            // Hospitalario - Algunos items de órdenes médicas
            items.add(new ItemRevisionDTO("50", EstadoItem.NO_REGISTRADO, null));
            items.add(new ItemRevisionDTO("51", textoCompleto.contains("VO") ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
            items.add(new ItemRevisionDTO("52", (textoCompleto.contains("EV") || textoCompleto.contains("IV")) ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
            items.add(new ItemRevisionDTO("53", textoCompleto.contains("GLUCO") ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
            for (int i = 54; i <= 58; i++) items.add(new ItemRevisionDTO(String.valueOf(i), EstadoItem.NO_REGISTRADO, null));
            items.add(new ItemRevisionDTO("59", (textoCompleto.contains("F-75") || textoCompleto.contains("F75")) ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
            for (int i = 60; i <= 69; i++) items.add(new ItemRevisionDTO(String.valueOf(i), EstadoItem.NO_REGISTRADO, null));
        }

        // SECCIÓN d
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
