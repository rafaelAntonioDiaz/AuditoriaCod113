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

            // Saltar encabezados
            if (rows.hasNext()) rows.next();

            while (rows.hasNext()) {
                Row currentRow = rows.next();
                
                String codEve = getCellValueAsString(currentRow.getCell(0));
                if (!"113".equals(codEve)) continue;

                String nitStr = getCellValueAsString(currentRow.getCell(10));
                if (nitStr == null || nitStr.isEmpty()) continue;
                
                Long nitUpgd = parseLong(nitStr);
                String nomUpgd = getCellValueAsString(currentRow.getCell(11));

                IPS ips = ipsRepository.findById(nitUpgd)
                        .orElseGet(() -> ipsRepository.save(new IPS(nitUpgd, nomUpgd)));

                CasoSivigila caso = new CasoSivigila();
                caso.setIps(ips);
                caso.setTipoId(getCellValueAsString(currentRow.getCell(2)));
                caso.setNumeroId(getCellValueAsString(currentRow.getCell(3)));
                caso.setPrimerNombre(getCellValueAsString(currentRow.getCell(4)));
                caso.setSegundoNombre(getCellValueAsString(currentRow.getCell(5)));
                caso.setPrimerApellido(getCellValueAsString(currentRow.getCell(6)));
                caso.setSegundoApellido(getCellValueAsString(currentRow.getCell(7)));
                caso.setFechaNacimiento(getCellValueAsLocalDate(currentRow.getCell(8)));
                caso.setSexo(getCellValueAsString(currentRow.getCell(12)));
                caso.setEapb(getCellValueAsString(currentRow.getCell(13)));
                caso.setTipoAfiliacion(getCellValueAsString(currentRow.getCell(14)));
                
                String pacHos = getCellValueAsString(currentRow.getCell(21)); // pac_hos_
                caso.setPacienteHospitalizado("1".equals(pacHos));
                
                String tipoManej = getCellValueAsString(currentRow.getCell(22)); // tipo_manej
                caso.setTipoManejo("1".equals(tipoManej) ? TipoManejo.HOSPITALARIO : TipoManejo.AMBULATORIO);
                
                caso.setFechaNotificacion(getCellValueAsLocalDate(currentRow.getCell(25))); // fec_not
                caso.setDiagnosticoMedico(getCellValueAsString(currentRow.getCell(31))); // diag_medic
                
                String zscorePt = getCellValueAsString(currentRow.getCell(32));
                caso.setZscorePT(zscorePt != null ? zscorePt.replace(",", ".") : null);
                
                caso.setZscoreTE(getCellValueAsString(currentRow.getCell(33)));
                caso.setClasificacionPeso(parseInt(getCellValueAsString(currentRow.getCell(34))));
                caso.setClasificacionTalla(parseInt(getCellValueAsString(currentRow.getCell(35))));
                caso.setPesoActual(getCellValueAsString(currentRow.getCell(36)));
                caso.setTallaActual(getCellValueAsString(currentRow.getCell(37)));
                caso.setPerimetroBraquial(getCellValueAsString(currentRow.getCell(38)));
                caso.setEdema(parseInt(getCellValueAsString(currentRow.getCell(39))));
                
                // Nombres madre
                String nom1Ma = getCellValueAsString(currentRow.getCell(40));
                String ape1Ma = getCellValueAsString(currentRow.getCell(42));
                caso.setNombreMadre((nom1Ma != null ? nom1Ma : "") + " " + (ape1Ma != null ? ape1Ma : ""));
                
                String tipMa = getCellValueAsString(currentRow.getCell(44));
                String numMa = getCellValueAsString(currentRow.getCell(45));
                caso.setIdMadre((tipMa != null ? tipMa : "") + (numMa != null ? numMa : ""));

                casoSivigilaRepository.save(caso);
                resumen.put(nomUpgd, resumen.getOrDefault(nomUpgd, 0) + 1);
            }
        }
        return resumen;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue();
            case NUMERIC: 
                if (DateUtil.isCellDateFormatted(cell)) return cell.getDateCellValue().toString();
                return String.valueOf((long)cell.getNumericCellValue());
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            default: return null;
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
        try { return val != null ? Long.parseLong(val) : null; } catch (Exception e) { return null; }
    }

    private Integer parseInt(String val) {
        try { return val != null ? Integer.parseInt(val) : null; } catch (Exception e) { return null; }
    }
}
