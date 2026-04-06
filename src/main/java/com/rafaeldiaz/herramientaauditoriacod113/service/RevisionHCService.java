package com.rafaeldiaz.herramientaauditoriacod113.service;

import com.rafaeldiaz.herramientaauditoriacod113.domain.CasoSivigila;
import com.rafaeldiaz.herramientaauditoriacod113.domain.ItemRevision;
import com.rafaeldiaz.herramientaauditoriacod113.domain.RevisionHC;
import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.EstadoRevision;
import com.rafaeldiaz.herramientaauditoriacod113.mapper.HCMapperFactory;
import com.rafaeldiaz.herramientaauditoriacod113.mapper.IPSHCMapper;
import com.rafaeldiaz.herramientaauditoriacod113.repository.RevisionHCRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RevisionHCService {

    private final RevisionHCRepository revisionRepository;
    private final HCMapperFactory mapperFactory;
    private final FRHCDNTCalculatorService calculatorService;

    @Transactional
    public RevisionHC crearRevision(CasoSivigila caso, Map<Integer, String> textoPorPagina) {
        RevisionHC revision = new RevisionHC();
        revision.setCaso(caso);
        revision.setSesion(caso.getSesion());
        revision.setTipoManejo(caso.getTipoManejo());
        revision.setEstado(EstadoRevision.BORRADOR);
        revision.setFechaCreacion(LocalDateTime.now());

        IPSHCMapper mapper = mapperFactory.obtener(caso.getIps().getNit());
        List<IPSHCMapper.ItemRevisionDTO> dtos = mapper.extraer(textoPorPagina, caso);

        List<ItemRevision> items = dtos.stream().map(dto -> {
            ItemRevision item = new ItemRevision();
            item.setRevision(revision);
            item.setCodigoItem(dto.codigoItem());
            item.setEstadoReportadoHC(dto.estado());
            item.setInformacionAdicional(dto.informacionAdicional());
            item.setNoRegistrado(dto.estado() == com.rafaeldiaz.herramientaauditoriacod113.domain.enums.EstadoItem.NO_REGISTRADO);
            
            // Cargar descripción del ítem
            item.setDescripcion(getDescripcionForItem(dto.codigoItem()));
            
            return item;
        }).collect(Collectors.toList());

        revision.setItems(items);
        calculatorService.calcularTotalesYSemaforo(revision);

        return revisionRepository.save(revision);
    }

    private String getDescripcionForItem(String codigo) {
        return switch (codigo) {
            case "1" -> "Peso al nacer (g)";
            case "2" -> "Talla al nacer (cm)";
            case "3" -> "Semanas de gestación";
            case "4" -> "Complicaciones durante el parto";
            case "5" -> "Discapacidad";
            case "6" -> "Recibió leche materna";
            case "7" -> "Tiempo en meses que recibió LM";
            case "8" -> "Servicio al que ingresa";
            case "9" -> "Motivo de consulta";
            case "10" -> "Fecha de ingreso";
            case "11" -> "Fecha de egreso";
            case "12" -> "Se indaga sobre alimentación (tipo de alimentos)";
            case "13" -> "Consistencia de alimentos";
            case "14" -> "Cantidad de alimentos por comida";
            case "15" -> "Recibe actualmente LM";
            case "16" -> "Recibe fórmula comercial";
            case "17" -> "Elemento para ofrecer alimentación";
            case "18" -> "Descripción preparación fórmula";
            case "19" -> "Peso al ingreso";
            case "20" -> "Talla al ingreso";
            case "21" -> "Perímetro braquial";
            case "22" -> "Clasificación antropométrica";
            case "23" -> "Coincide clasificación P/T T/E con Z-score";
            case "24" -> "No se observan inconsistencias";
            case "25" -> "Otros signos clínicos de desnutrición";
            case "26" -> "Evaluación presencia de edema";
            case "27" -> "Clasificación del edema (+/++/+++)";
            case "28" -> "Prueba de apetito";
            case "29" -> "Tiempo diagnóstico (< 2h, 2-6h, etc.)";
            case "30" -> "Diagnóstico médico registrado";
            case "31" -> "Ficha de notificación SIVIGILA";
            case "32" -> "Oportunidad diagnóstico -> definición de escenario";
            case "33" -> "Manejo ambulatorio (> 6 meses, activo, sin complicaciones)";
            case "34" -> "Prueba de apetito positiva";
            case "35" -> "Manejo hospitalario < 6 meses";
            case "36" -> "Manejo hospitalario > 6 meses con comorbilidad";
            case "37" -> "Antibiótico amplio espectro (solo DNT severa)";
            case "38" -> "Ácido fólico";
            case "39" -> "Paraclínicos básicos (Hb, glicemia, P de O)";
            case "40" -> "No se prescriben otros micronutrientes";
            case "41" -> "Vacunación + desparasitación";
            case "42" -> "FTLC prescrita correctamente";
            case "43" -> "Información a madre sobre FTLC";
            case "44" -> "Recomienda LM si amamantado";
            case "45" -> "Orienta inicio gradual complementaria";
            case "46" -> "Aumento gradual dosis FTLC";
            case "47" -> "Esquema seguimiento (7, 15, 30 días)";
            case "48" -> "Indaga consumo FTLC en seguimiento";
            case "49" -> "Madre recibe apoyo para LM (< 6 meses)";
            case "50" -> "Secuencia lógica de acciones";
            case "51" -> "Tratamiento vía oral (alerta/consciente)";
            case "52" -> "Tratamiento parenteral (letárgico/inconsciente)";
            case "53" -> "Glicemia inicial";
            case "54" -> "Tratamiento hipoglicemia vía oral";
            case "55" -> "Oximetría y oxígeno";
            case "56" -> "Prevención/manejo hipotermia";
            case "57" -> "Hidratación correcta (evitar parenteral)";
            case "58" -> "Hb inicial (anemia)";
            case "59" -> "Manejo nutricional con fórmulas";
            case "60" -> "Inicio F75 con TSS / vaso/cuchara";
            case "61" -> "Oportunidad dx -> inicio manejo (<2h)";
            case "62" -> "No se administran líquidos parenterales";
            case "63" -> "Tiempo entre Dx y primera toma F-75";
            case "64" -> "Fórmula comercial transición";
            case "65" -> "LM continúa en 6-23 meses hospitalizados";
            case "66" -> "F75 con técnica taza o vaso";
            case "67" -> "FTLC en transición";
            case "68" -> "Orientación egreso (técnica vaso/cuchara)";
            case "69" -> "Seguimiento relactancia / extracción manual";
            case "70" -> "Criterios de egreso";
            case "71" -> "Continúa en manejo / seguimiento";
            default -> "Ítem " + codigo;
        };
    }

    @Transactional
    public RevisionHC guardarRevision(RevisionHC revision) {
        calculatorService.calcularTotalesYSemaforo(revision);
        return revisionRepository.save(revision);
    }

    @Transactional
    public RevisionHC aprobarRevision(RevisionHC revision) {
        revision.setEstado(EstadoRevision.APROBADO);
        revision.setFechaAprobacion(LocalDateTime.now());
        calculatorService.calcularTotalesYSemaforo(revision);
        return revisionRepository.save(revision);
    }
}
