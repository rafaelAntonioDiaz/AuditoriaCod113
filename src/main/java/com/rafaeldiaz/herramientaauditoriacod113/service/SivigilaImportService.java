package com.rafaeldiaz.herramientaauditoriacod113.service;

import com.rafaeldiaz.herramientaauditoriacod113.domain.CasoSivigila;
import com.rafaeldiaz.herramientaauditoriacod113.domain.IPS;
import com.rafaeldiaz.herramientaauditoriacod113.domain.SesionAuditoria;
import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.TipoManejo;
import com.rafaeldiaz.herramientaauditoriacod113.repository.CasoSivigilaRepository;
import com.rafaeldiaz.herramientaauditoriacod113.repository.IPSRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

@Service
@RequiredArgsConstructor
public class SivigilaImportService {

    private final IPSRepository ipsRepository;
    private final CasoSivigilaRepository casoSivigilaRepository;

    @Transactional
    public Map<String, Integer> importarExcel(InputStream is, SesionAuditoria sesion) throws Exception {
        Map<String, Integer> resumen = new HashMap<>();
        try (Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rows = sheet.iterator();

            if (!rows.hasNext()) return resumen;

            // Leer encabezados y mapear columnas
            Row headerRow = rows.next();
            Map<String, Integer> colMap = mapHeaders(headerRow);
            System.out.println("[DEBUG_LOG] Columnas mapeadas: " + colMap);

            if (sesion == null || sesion.getId() == null) {
                throw new IllegalArgumentException("La sesión de auditoría debe estar guardada antes de importar.");
            }

            while (rows.hasNext()) {
                Row currentRow = rows.next();
                if (currentRow == null) continue;

                String codEve = getCellValueFromMap(currentRow, colMap, "cod_eve", 0);
                if (!"113".equals(codEve)) continue;

                String nitStr = getCellValueFromMap(currentRow, colMap, "nit_upgd", 10);
                if (nitStr == null || nitStr.trim().isEmpty()) {
                    System.out.println("[DEBUG_LOG] NIT vacío en fila " + currentRow.getRowNum());
                    continue;
                }

                Long nitUpgd = parseLong(nitStr);
                if (nitUpgd == null) {
                    System.out.println("[DEBUG_LOG] No se pudo parsear el NIT: '" + nitStr + "' en fila " + currentRow.getRowNum() + " (Columna " + colMap.getOrDefault("nit_upgd", 10) + ")");
                    continue;
                }

                String nomUpgd = getCellValueFromMap(currentRow, colMap, "nom_upgd", 11);
                if (nomUpgd == null || nomUpgd.trim().isEmpty()) {
                    nomUpgd = "IPS SIN NOMBRE (NIT: " + nitUpgd + ")";
                }

                final String finalNomUpgd = nomUpgd;
                IPS ips = ipsRepository.findById(nitUpgd)
                        .orElseGet(() -> ipsRepository.save(new IPS(nitUpgd, finalNomUpgd)));

                CasoSivigila caso = new CasoSivigila();
                caso.setIps(ips);
                caso.setSesion(sesion);
                caso.setTipoId(getCellValueFromMap(currentRow, colMap, "tip_ide_", 2));
                caso.setNumeroId(getCellValueFromMap(currentRow, colMap, "num_ide_", 3));
                caso.setPrimerNombre(getCellValueFromMap(currentRow, colMap, "pri_nom_", 4));
                caso.setSegundoNombre(getCellValueFromMap(currentRow, colMap, "seg_nom_", 5));
                caso.setPrimerApellido(getCellValueFromMap(currentRow, colMap, "pri_ape_", 6));
                caso.setSegundoApellido(getCellValueFromMap(currentRow, colMap, "seg_ape_", 7));
                caso.setFechaNacimiento(getCellValueAsLocalDate(currentRow.getCell(colMap.getOrDefault("fec_nac_", 8))));
                
                // Algunos campos cambian de nombre según la versión del SIVIGILA
                caso.setSexo(getCellValueFromMap(currentRow, colMap, "sexo_", 12));
                caso.setEapb(getCellValueFromMap(currentRow, colMap, "cod_ase_", 13));
                caso.setTipoAfiliacion(getCellValueFromMap(currentRow, colMap, "tip_ss_", 14));

                String pacHos = getCellValueFromMap(currentRow, colMap, "pac_hos_", 21);
                caso.setPacienteHospitalizado("1".equals(pacHos));

                String tipoManej = getCellValueFromMap(currentRow, colMap, "tipo_manej", 22);
                caso.setTipoManejo("1".equals(tipoManej) ? TipoManejo.HOSPITALARIO : TipoManejo.AMBULATORIO);

                caso.setFechaNotificacion(getCellValueAsLocalDate(currentRow.getCell(colMap.getOrDefault("fec_not", 25))));
                caso.setDiagnosticoMedico(getCellValueFromMap(currentRow, colMap, "diag_medic", 31));

                String zscorePt = getCellValueFromMap(currentRow, colMap, "zscore_pt", 32);
                caso.setZscorePT(zscorePt != null ? zscorePt.replace(",", ".") : null);

                caso.setZscoreTE(getCellValueFromMap(currentRow, colMap, "zscore_te", 33));
                caso.setClasificacionPeso(parseInt(getCellValueFromMap(currentRow, colMap, "clas_peso", 34)));
                caso.setClasificacionTalla(parseInt(getCellValueFromMap(currentRow, colMap, "clas_talla", 35)));
                caso.setPesoActual(getCellValueFromMap(currentRow, colMap, "peso_act", 36));
                caso.setTallaActual(getCellValueFromMap(currentRow, colMap, "talla_act", 37));
                caso.setPerimetroBraquial(getCellValueFromMap(currentRow, colMap, "per_braqui", 38));
                caso.setEdema(parseInt(getCellValueFromMap(currentRow, colMap, "edema", 39)));

                // Nombres madre
                String nom1Ma = getCellValueFromMap(currentRow, colMap, "pri_nom_ma", 40);
                String ape1Ma = getCellValueFromMap(currentRow, colMap, "pri_ape_ma", 42);
                caso.setNombreMadre((nom1Ma != null ? nom1Ma : "") + " " + (ape1Ma != null ? ape1Ma : ""));

                String tipMa = getCellValueFromMap(currentRow, colMap, "tip_ide_ma", 44);
                String numMa = getCellValueFromMap(currentRow, colMap, "num_ide_ma", 45);
                caso.setIdMadre((tipMa != null ? tipMa : "") + (numMa != null ? numMa : ""));

                casoSivigilaRepository.save(caso);
                resumen.put(finalNomUpgd, resumen.getOrDefault(finalNomUpgd, 0) + 1);
            }
        }
        return resumen;
    }

    private Map<String, Integer> mapHeaders(Row headerRow) {
        Map<String, Integer> colMap = new HashMap<>();
        if (headerRow == null) return colMap;
        for (Cell cell : headerRow) {
            String header = getCellValueAsString(cell);
            if (header != null) {
                colMap.put(header.toLowerCase().trim(), cell.getColumnIndex());
            }
        }
        return colMap;
    }

    private String getCellValueFromMap(Row row, Map<String, Integer> colMap, String columnName, int defaultIdx) {
        Integer idx = colMap.get(columnName.toLowerCase().trim());
        if (idx == null) {
            // Reintentar sin guion bajo final si aplica (algunas versiones omiten el _)
            if (columnName.endsWith("_")) {
                idx = colMap.get(columnName.substring(0, columnName.length() - 1).toLowerCase().trim());
            }
        }
        return getCellValueAsString(row.getCell(idx != null ? idx : defaultIdx));
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case STRING: 
                return cell.getStringCellValue().trim();
            case NUMERIC: 
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                }
                double numericValue = cell.getNumericCellValue();
                if (numericValue == (long) numericValue) {
                    return String.valueOf((long) numericValue);
                } else {
                    return String.valueOf(numericValue);
                }
            case BOOLEAN: 
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue().trim();
                } catch (Exception e) {
                    return String.valueOf(cell.getNumericCellValue());
                }
            default: 
                return null;
        }
    }

    private LocalDate getCellValueAsLocalDate(Cell cell) {
        if (cell == null) return null;
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getDateCellValue().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        return null;
    }

    private Long parseLong(String val) {
        if (val == null || val.isEmpty()) return null;
        try { 
            return Long.parseLong(val.split("\\.")[0]); 
        } catch (Exception e) { 
            return null; 
        }
    }

    private Integer parseInt(String val) {
        if (val == null || val.isEmpty()) return null;
        try { 
            return Integer.parseInt(val.split("\\.")[0]); 
        } catch (Exception e) { 
            return null; 
        }
    }
}
