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
    public List<ItemRevisionDTO> extraer(Map<Integer, String> textoPorPagina,
                                          CasoSivigila caso) {
        String textoCompleto = String.join("\n", textoPorPagina.values());
        List<ItemRevisionDTO> items = new ArrayList<>();

        // === SECCIÓN a: Criterios para la definición del caso ===

        // Ítem 1: Peso al nacer (g)
        String pesoNacer = extraerConPatrones(textoCompleto,
            "(?i)peso al (na[cs]er|nacimiento)[:\\s]*([\\d\\.]+)\\s*(g|gr|gramos|kg)?", 2);
        items.add(new ItemRevisionDTO("1",
            pesoNacer != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, pesoNacer));

        // Ítem 2: Talla al nacer (cm)
        String tallaNacer = extraerConPatrones(textoCompleto,
            "(?i)talla al (na[cs]er|nacimiento)[:\\s]*([\\d\\.]+)\\s*(cm)?", 2);
        items.add(new ItemRevisionDTO("2",
            tallaNacer != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, tallaNacer));

        // Ítem 3: Semanas de gestación
        String semanasGest = extraerConPatrones(textoCompleto,
            "(?i)(\\d{2})\\s*semanas\\s*de\\s*gestac", 1);
        items.add(new ItemRevisionDTO("3",
            semanasGest != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, semanasGest));

        // Ítem 4: Complicaciones durante el parto
        String complicaciones = extraerConPatrones(textoCompleto,
            "(?i)complicaciones\\s*durante\\s*el\\s*parto[:\\s]*([^\\n]{1,80})", 1);
        EstadoItem estadoComp = complicaciones != null ?
            (complicaciones.toUpperCase().contains("NO") ? EstadoItem.NO : EstadoItem.SI)
            : EstadoItem.NO_REGISTRADO;
        items.add(new ItemRevisionDTO("4", estadoComp, complicaciones));

        // Ítem 5: Discapacidad
        String discapacidad = extraerConPatrones(textoCompleto,
            "(?i)discapacidad[:\\s]*([^\\n]{1,60})", 1);
        items.add(new ItemRevisionDTO("5",
            discapacidad != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, discapacidad));

        // Ítem 6: Recibió leche materna
        boolean mencionaLM = textoCompleto.toUpperCase().contains("LACTANCIA MATERNA")
                || textoCompleto.toUpperCase().contains("LECHE MATERNA");
        items.add(new ItemRevisionDTO("6",
            mencionaLM ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, mencionaLM ? "Sí" : null));

        // Ítem 7: Tiempo en meses que recibió LM
        String tiempoLM = extraerConPatrones(textoCompleto,
            "(?i)(\\d+)\\s*mes(es)?\\s*(de\\s*)?leche\\s*materna", 1);
        items.add(new ItemRevisionDTO("7",
            tiempoLM != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            tiempoLM != null ? tiempoLM + " meses" : null));

        // Ítem 8: Servicio al que ingresa
        String servicio = null;
        String[] serviciosClave = {"URGENCIAS","PEDIATRIA","MEDICINA GENERAL","ENFERMERIA","UCI","NUTRICION","CYD"};
        for (String s : serviciosClave) {
            if (textoCompleto.toUpperCase().contains(s)) {
                servicio = s; break;
            }
        }
        items.add(new ItemRevisionDTO("8",
            servicio != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, servicio));

        // Ítem 9: Motivo de consulta
        String motivo = extraerConPatrones(textoCompleto,
            "(?i)motivo\\s*(de\\s*)?consulta[:\\s]*([^\\n]{1,120})", 2);
        items.add(new ItemRevisionDTO("9",
            motivo != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, motivo));

        // Ítem 10: Fecha de ingreso
        String fechaIngreso = extraerConPatrones(textoCompleto,
            "(?i)fecha\\s*(de\\s*)?ingreso[:\\s]*(\\d{4}/\\d{2}/\\d{2}|\\d{2}/\\d{2}/\\d{4})", 2);
        items.add(new ItemRevisionDTO("10",
            fechaIngreso != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, fechaIngreso));

        // Ítem 11: Fecha de egreso
        String fechaEgreso = extraerConPatrones(textoCompleto,
            "(?i)fecha\\s*(de\\s*)?egreso[:\\s]*(\\d{4}/\\d{2}/\\d{2}|\\d{2}/\\d{2}/\\d{4}|salida)", 2);
        items.add(new ItemRevisionDTO("11",
            fechaEgreso != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, fechaEgreso));

        // Ítem 12: Se indaga sobre alimentación
        boolean alimentacion = textoCompleto.toUpperCase().contains("ALIMENTACI")
            && (textoCompleto.toUpperCase().contains("TIPO") || textoCompleto.toUpperCase().contains("CEBADA") || textoCompleto.toUpperCase().contains("COMPLEMENTARI"));
        items.add(new ItemRevisionDTO("12", alimentacion ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 13: Consistencia de alimentos
        boolean consistencia = textoCompleto.toUpperCase().contains("CONSISTENCIA") || textoCompleto.toUpperCase().contains("BLANDA") || textoCompleto.toUpperCase().contains("LIQUIDA");
        items.add(new ItemRevisionDTO("13", consistencia ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 14: Cantidad de alimentos por comida
        boolean cantidad = textoCompleto.toUpperCase().contains("CANTIDAD") && textoCompleto.toUpperCase().contains("COMIDA");
        items.add(new ItemRevisionDTO("14", cantidad ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 15: Recibe actualmente LM
        boolean recibeActual = textoCompleto.toUpperCase().contains("LACTANCIA MATERNA A LIBRE DEMANDA") || textoCompleto.toUpperCase().contains("RECIBIENDO.*LACTANCIA");
        items.add(new ItemRevisionDTO("15", recibeActual ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, recibeActual ? "Sí" : null));

        // Ítem 16: Recibe fórmula comercial
        boolean formulaComercial = textoCompleto.toUpperCase().contains("F-75") || textoCompleto.toUpperCase().contains("FORMULA F75") || textoCompleto.toUpperCase().contains("FORMULA LACTEA") || textoCompleto.toUpperCase().contains("SIMILAC");
        items.add(new ItemRevisionDTO("16", formulaComercial ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, formulaComercial ? "Sí" : null));

        // Ítem 17: Elemento para ofrecer alimentación
        String elementoAlimentacion = null;
        if (textoCompleto.toUpperCase().contains("CUCHARA") || textoCompleto.toUpperCase().contains("JERINGA") || textoCompleto.toUpperCase().contains("TAZA") || textoCompleto.toUpperCase().contains("VASO"))
            elementoAlimentacion = extraerConPatrones(textoCompleto, "(?i)(cuchara|jeringa|taza|vaso|bib[eé]r[oó]n)", 1);
        items.add(new ItemRevisionDTO("17", elementoAlimentacion != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, elementoAlimentacion));

        // Ítem 18: Descripción preparación fórmula
        String preparacion = extraerConPatrones(textoCompleto, "(?i)diluir[^\\n]{0,150}", 0);
        items.add(new ItemRevisionDTO("18", preparacion != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, preparacion));

        // Ítem 19: Peso al ingreso
        String peso = extraerConPatrones(textoCompleto, "(?i)peso[:\\s]*([\\d][\\d,\\.]+)\\s*(?:kg|gr|g)?", 1);
        if (peso == null) peso = extraerConPatrones(textoCompleto, "(?i)PESO\\(Kg\\)[:\\s]*([\\d\\,\\.]+)", 1);
        String pesoFinal = peso != null ? peso : caso.getPesoActual();
        items.add(new ItemRevisionDTO("19", pesoFinal != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, pesoFinal));

        // Ítem 20: Talla al ingreso
        String talla = extraerConPatrones(textoCompleto, "(?i)talla[:\\s]*([\\d][\\d,\\.]+)\\s*(?:cm|cc|mt)?", 1);
        if (talla == null) talla = extraerConPatrones(textoCompleto, "(?i)TALLA\\(Cm\\)[:\\s]*([\\d\\,\\.]+)", 1);
        String tallaFinal = talla != null ? talla : caso.getTallaActual();
        items.add(new ItemRevisionDTO("20", tallaFinal != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, tallaFinal));

        // Ítem 21: Perímetro braquial
        String pb = extraerConPatrones(textoCompleto, "(?i)per[ií]metro\\s*braquial[:\\s]*([\\d][\\d,\\.]+)", 1);
        String pbFinal = pb != null ? pb : caso.getPerimetroBraquial();
        items.add(new ItemRevisionDTO("21", pbFinal != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, pbFinal));

        // Ítem 22: Clasificación antropométrica
        String clasificacion = extraerConPatrones(textoCompleto, "(?i)(desnutrici[oó]n\\s*(proteico.{0,20}(moderada|severa|leve)|aguda[\\s\\w]*(?:moderada|severa|leve)))", 0);
        items.add(new ItemRevisionDTO("22", clasificacion != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, clasificacion));

        // Ítem 23: Coincide clasificación P/T T/E con Z-score
        boolean coincide = caso.getZscorePT() != null && !caso.getZscorePT().isBlank();
        items.add(new ItemRevisionDTO("23", coincide ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, caso.getZscorePT()));

        // Ítem 24: No se observan inconsistencias
        items.add(new ItemRevisionDTO("24", (clasificacion != null && coincide) ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 25: Otros signos clínicos de desnutrición
        boolean signosClinicas = textoCompleto.toUpperCase().contains("DELGAD") || textoCompleto.toUpperCase().contains("PIEL") || textoCompleto.toUpperCase().contains("ALOPECIA") || textoCompleto.toUpperCase().contains("PALIDEZ");
        items.add(new ItemRevisionDTO("25", signosClinicas ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 26: Evaluación presencia de edema
        boolean edemaEvaluado = textoCompleto.toUpperCase().contains("EDEMA");
        String textoEdema = extraerConPatrones(textoCompleto, "(?i)edema[:\\s]*([^\\n]{1,80})", 1);
        items.add(new ItemRevisionDTO("26", edemaEvaluado ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, textoEdema));

        // Ítem 27: Clasificación del edema (+/++/+++)
        boolean clasificaEdema = textoCompleto.contains("(+)") || textoCompleto.contains("(++)") || textoCompleto.contains("(+++)") || (edemaEvaluado && textoCompleto.toUpperCase().contains("NO PRESENTA EDEMA"));
        items.add(new ItemRevisionDTO("27", clasificaEdema ? EstadoItem.SI : EstadoItem.NA, textoEdema));

        // Ítem 28: Prueba de apetito
        String pruebaApetito = extraerConPatrones(textoCompleto, "(?i)prueba\\s*de\\s*apetito[:\\s]*([^\\n]{1,100})", 1);
        items.add(new ItemRevisionDTO("28", pruebaApetito != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, pruebaApetito));

        // Ítem 29: Tiempo diagnóstico
        String tiempoDx = extraerConPatrones(textoCompleto, "(?i)(<\\s*2\\s*h|2\\s*a\\s*6\\s*h|7\\s*a\\s*12\\s*h|m[aá]s\\s*tiempo)", 0);
        items.add(new ItemRevisionDTO("29", tiempoDx != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, tiempoDx));

        // Ítem 30: Diagnóstico médico registrado
        boolean dxRegistrado = textoCompleto.toUpperCase().contains("DESNUTRICION") || textoCompleto.toUpperCase().contains("E44") || textoCompleto.toUpperCase().contains("E43");
        String dxTexto = extraerConPatrones(textoCompleto, "(?i)(E4[0-4][0-9X])[^\\n]{0,80}", 0);
        items.add(new ItemRevisionDTO("30", dxRegistrado ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, dxTexto != null ? dxTexto : caso.getDiagnosticoMedico()));

        // Ítem 31: Ficha de notificación SIVIGILA
        boolean fichaNotificacion = textoCompleto.toUpperCase().contains("SIVIGILA") || textoCompleto.toUpperCase().contains("NOTIFICACI");
        items.add(new ItemRevisionDTO("31", fichaNotificacion ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // === SECCIÓN b: Criterios para la definición de Escenario de Manejo ===

        // Ítem 32: Oportunidad diagnóstico
        items.add(new ItemRevisionDTO("32", tiempoDx != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, tiempoDx));

        // Ítem 33: Manejo ambulatorio
        if (caso.getTipoManejo() == TipoManejo.AMBULATORIO) {
            boolean manejoAmb = textoCompleto.toUpperCase().contains("MANEJO AMBULATORIO") || textoCompleto.toUpperCase().contains("TRATAMIENTO AMBULATORIO");
            items.add(new ItemRevisionDTO("33", manejoAmb ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        } else {
            items.add(new ItemRevisionDTO("33", EstadoItem.NA, null));
        }

        // Ítem 34: Prueba de apetito positiva
        boolean apetitoPositivo = textoCompleto.toUpperCase().contains("PRUEBA DE APETITO POSITIVA") || textoCompleto.toUpperCase().contains("APETITO POSITIV");
        items.add(new ItemRevisionDTO("34", apetitoPositivo ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 35: Manejo hospitalario < 6 meses
        if (caso.getTipoManejo() == TipoManejo.HOSPITALARIO) {
            boolean menorSeisMeses = textoCompleto.toUpperCase().matches("(?s).*\\d\\s*MES[ES]{0,2}\\s*DE\\s*EDAD.*HOSPITALI.*") || textoCompleto.toUpperCase().contains("LACTANTE MENOR") || textoCompleto.toUpperCase().contains("MENOR DE 6");
            items.add(new ItemRevisionDTO("35", menorSeisMeses ? EstadoItem.SI : EstadoItem.NA, null));
        } else {
            items.add(new ItemRevisionDTO("35", EstadoItem.NA, null));
        }

        // Ítem 36: Manejo hospitalario > 6 meses con comorbilidad
        if (caso.getTipoManejo() == TipoManejo.HOSPITALARIO) {
            boolean comorbilidad = textoCompleto.toUpperCase().contains("COMORBILIDAD") || textoCompleto.toUpperCase().contains("AMIGDALITIS") || textoCompleto.toUpperCase().contains("RINOFARINGITIS") || textoCompleto.toUpperCase().contains("BRONCONEUMONIA");
            items.add(new ItemRevisionDTO("36", comorbilidad ? EstadoItem.SI : EstadoItem.NA, null));
        } else {
            items.add(new ItemRevisionDTO("36", EstadoItem.NA, null));
        }

        // === SECCIÓN c.a: Plan de manejo AMBULATORIO (ítems 37-49) ===
        if (caso.getTipoManejo() == TipoManejo.AMBULATORIO) {
            agregarItemsAmbulatorio(items, textoCompleto);
        } else {
            for (int i = 37; i <= 49; i++) items.add(new ItemRevisionDTO(String.valueOf(i), EstadoItem.NA, null));
        }

        // === SECCIÓN c.b: Plan de manejo HOSPITALARIO (ítems 50-69) ===
        if (caso.getTipoManejo() == TipoManejo.HOSPITALARIO) {
            agregarItemsHospitalario(items, textoCompleto);
        } else {
            for (int i = 50; i <= 69; i++) items.add(new ItemRevisionDTO(String.valueOf(i), EstadoItem.NA, null));
        }

        // === SECCIÓN d: Egreso (ítems 70-71) ===
        boolean criteriosEgreso = textoCompleto.toUpperCase().contains("CRITERIOS DE EGRESO") || textoCompleto.toUpperCase().contains("PUNTAJE Z MAYOR DE") || textoCompleto.toUpperCase().contains("CLINICAMENTE BIEN");
        items.add(new ItemRevisionDTO("70", criteriosEgreso ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        boolean continuaManejo = textoCompleto.toUpperCase().contains("CONTINUA EN MANEJO") || textoCompleto.toUpperCase().contains("SEGUIMIENTO") || textoCompleto.toUpperCase().contains("CONTROL AMBULATORIO");
        items.add(new ItemRevisionDTO("71", continuaManejo ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        return items;
    }

    private void agregarItemsAmbulatorio(List<ItemRevisionDTO> items, String texto) {
        items.add(new ItemRevisionDTO("37", (texto.toUpperCase().contains("ANTIBIOTICO") || texto.toUpperCase().contains("AZITROMICINA") || texto.toUpperCase().contains("AMOXICILINA")) ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        items.add(new ItemRevisionDTO("38", (texto.toUpperCase().contains("ACIDO FOLICO") || texto.toUpperCase().contains("ÁCIDO FÓLICO")) ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        boolean paraclinicos = (texto.toUpperCase().contains("HEMOGLOBINA") || texto.toUpperCase().contains("HB") || texto.toUpperCase().contains("HEMOGRAMA")) && (texto.toUpperCase().contains("GLUCOSA") || texto.toUpperCase().contains("GLICEMIA"));
        items.add(new ItemRevisionDTO("39", paraclinicos ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        boolean micronutrientes = texto.toUpperCase().contains("VITAMINA A") || texto.toUpperCase().contains("HIERRO") || texto.toUpperCase().contains("ZINC");
        items.add(new ItemRevisionDTO("40", !micronutrientes ? EstadoItem.SI : EstadoItem.NO, null));
        items.add(new ItemRevisionDTO("41", texto.toUpperCase().contains("VACUN") ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        items.add(new ItemRevisionDTO("42", (texto.toUpperCase().contains("FTLC") || texto.toUpperCase().contains("PLUMPY") || texto.toUpperCase().contains("SOBRES")) ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        items.add(new ItemRevisionDTO("43", (texto.toUpperCase().contains("DOSIS DIARIA") && texto.toUpperCase().contains("ALMACENA")) || texto.toUpperCase().contains("ROEDORES") ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        items.add(new ItemRevisionDTO("44", (texto.toUpperCase().contains("LACTANCIA MATERNA") && texto.toUpperCase().contains("FTLC")) ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        items.add(new ItemRevisionDTO("45", (texto.toUpperCase().contains("COMPLEMENTARIA") || texto.toUpperCase().contains("DIETA FAMILIAR")) ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        items.add(new ItemRevisionDTO("46", (texto.toUpperCase().contains("AUMENTO GRADUAL") || texto.toUpperCase().contains("PRIMERA SEMANA")) ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        items.add(new ItemRevisionDTO("47", (texto.toUpperCase().contains("7") && texto.toUpperCase().contains("15") && texto.toUpperCase().contains("30")) ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        items.add(new ItemRevisionDTO("48", (texto.toUpperCase().contains("SEGUIMIENTO") && texto.toUpperCase().contains("FTLC")) ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        items.add(new ItemRevisionDTO("49", (texto.toUpperCase().contains("APOYO") && texto.toUpperCase().contains("LACTANCIA")) ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
    }

    private void agregarItemsHospitalario(List<ItemRevisionDTO> items, String texto) {
        items.add(new ItemRevisionDTO("50", (texto.toUpperCase().contains("ABCEDARIO") || texto.toUpperCase().contains("FASE DE ESTABILIZACI")) ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        items.add(new ItemRevisionDTO("51", (texto.toUpperCase().contains("VIA ORAL") || texto.toUpperCase().contains("VO ")) ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        boolean parenteral = texto.toUpperCase().contains("VIA PARENTERAL") || texto.toUpperCase().contains("ENDOVENOSO");
        items.add(new ItemRevisionDTO("52", parenteral ? EstadoItem.SI : EstadoItem.NA, null));
        boolean glicemia = texto.toUpperCase().contains("GLUCOMETRIA") || texto.toUpperCase().contains("GLICEMIA") || texto.toUpperCase().contains("GLUCOSA");
        items.add(new ItemRevisionDTO("53", glicemia ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        items.add(new ItemRevisionDTO("54", texto.toUpperCase().contains("HIPOGLICEMIA") ? EstadoItem.SI : EstadoItem.NA, null));
        boolean oximetria = texto.toUpperCase().contains("SAO2") || texto.toUpperCase().contains("SPO2") || texto.toUpperCase().contains("SATURACI");
        items.add(new ItemRevisionDTO("55", oximetria ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        boolean hipotermia = texto.toUpperCase().contains("HIPOTERMIA") || texto.toUpperCase().contains("TEMPERATURA CORPORAL") || texto.toUpperCase().contains("CURVA TERMICA") || texto.toUpperCase().contains("AMBIENTE TERMICO");
        items.add(new ItemRevisionDTO("56", hipotermia ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        boolean hidratacion = texto.toUpperCase().contains("HIDRATACI") || texto.toUpperCase().contains("SRO") || texto.toUpperCase().contains("ORAL LENTA");
        items.add(new ItemRevisionDTO("57", hidratacion ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        boolean hb = texto.toUpperCase().contains("HGB") || texto.toUpperCase().contains("HEMOGLOBINA") || texto.toUpperCase().contains("HEMOGRAMA");
        items.add(new ItemRevisionDTO("58", hb ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        boolean formulaTerapeutica = texto.toUpperCase().contains("F-75") || texto.toUpperCase().contains("F75") || texto.toUpperCase().contains("FORMULA F");
        items.add(new ItemRevisionDTO("59", formulaTerapeutica ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        boolean inicioF75 = texto.toUpperCase().contains("CUCHARA") || texto.toUpperCase().contains("JERINGA") || texto.toUpperCase().contains("TSS");
        items.add(new ItemRevisionDTO("60", inicioF75 ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        boolean menos2h = texto.toUpperCase().contains("<2H") || texto.toUpperCase().contains("< 2 H") || texto.toUpperCase().contains("MENOS DE 2");
        items.add(new ItemRevisionDTO("61", menos2h ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        boolean sinParenteral = !texto.toUpperCase().contains("LIQUIDOS ENDOVENOSOS") && !texto.toUpperCase().contains("SOLUCIÓN SALINA ENDOVENOSA");
        items.add(new ItemRevisionDTO("62", sinParenteral ? EstadoItem.SI : EstadoItem.NO, null));
        String tiempoF75 = extraerConPatrones(texto, "(?i)tiempo entre (dx|diagn[oó]stico)[^\\n]{0,80}", 0);
        items.add(new ItemRevisionDTO("63", tiempoF75 != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, tiempoF75));
        items.add(new ItemRevisionDTO("64", (texto.toUpperCase().contains("TRANSICI") && texto.toUpperCase().contains("FORMULA")) ? EstadoItem.SI : EstadoItem.NA, null));
        items.add(new ItemRevisionDTO("65", (texto.toUpperCase().contains("LACTANCIA MATERNA") && texto.toUpperCase().contains("HOSPITALI")) ? EstadoItem.SI : EstadoItem.NA, null));
        items.add(new ItemRevisionDTO("66", ((texto.toUpperCase().contains("TAZA") || texto.toUpperCase().contains("VASO")) && texto.toUpperCase().contains("F-75")) ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        boolean transicionFTLC = texto.toUpperCase().contains("TRANSICI") && texto.toUpperCase().contains("FTLC");
        items.add(new ItemRevisionDTO("67", transicionFTLC ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        items.add(new ItemRevisionDTO("68", (texto.toUpperCase().contains("EGRESO") && (texto.toUpperCase().contains("VASO") || texto.toUpperCase().contains("CUCHARA"))) ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        items.add(new ItemRevisionDTO("69", (texto.toUpperCase().contains("RELACTANCIA") || texto.toUpperCase().contains("EXTRACCION MANUAL") || texto.toUpperCase().contains("EXTRACCIÓN MANUAL")) ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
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
