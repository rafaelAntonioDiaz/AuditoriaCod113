package com.rafaeldiaz.herramientaauditoriacod113.service;

import com.rafaeldiaz.herramientaauditoriacod113.domain.CasoSivigila;
import com.rafaeldiaz.herramientaauditoriacod113.domain.IPS;
import com.rafaeldiaz.herramientaauditoriacod113.domain.SesionAuditoria;
import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.TipoManejo;
import com.rafaeldiaz.herramientaauditoriacod113.repository.CasoSivigilaRepository;
import com.rafaeldiaz.herramientaauditoriacod113.repository.IPSRepository;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class SivigilaImportServiceTest {

    private SivigilaImportService importService;

    @Mock
    private IPSRepository ipsRepository;

    @Mock
    private CasoSivigilaRepository casoSivigilaRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        importService = new SivigilaImportService(ipsRepository, casoSivigilaRepository);
    }

    @Test
    void testImportarExcel_Basic() throws Exception {
        // Preparar un Excel en memoria
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet();
        
        // Fila 0: Encabezados
        sheet.createRow(0);
        
        // Fila 1: Datos válidos (CodEve = 113)
        Row row1 = sheet.createRow(1);
        row1.createCell(0).setCellValue("113"); // cod_eve
        row1.createCell(10).setCellValue("900064250"); // nit_upgd
        row1.createCell(11).setCellValue("UNIDAD CLINICA SAN NICOLAS"); // nom_upgd
        row1.createCell(2).setCellValue("RC"); // tip_ide_
        row1.createCell(3).setCellValue("123456"); // num_ide_
        row1.createCell(21).setCellValue("1"); // pac_hos_ (hospitalizado)
        row1.createCell(22).setCellValue("1"); // tipo_manej (hospitalario)
        
        // Fila 2: Datos no deseados (CodEve != 113)
        Row row2 = sheet.createRow(2);
        row2.createCell(0).setCellValue("999");
        
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        workbook.write(bos);
        InputStream is = new ByteArrayInputStream(bos.toByteArray());
        workbook.close();

        // Mocks
        when(ipsRepository.findById(anyLong())).thenReturn(Optional.empty());
        when(ipsRepository.save(any(IPS.class))).thenAnswer(i -> i.getArguments()[0]);
        when(casoSivigilaRepository.save(any(CasoSivigila.class))).thenAnswer(i -> i.getArguments()[0]);

        SesionAuditoria sesion = new SesionAuditoria();
        Map<String, Integer> resumen = importService.importarExcel(is, sesion);

        assertEquals(1, resumen.get("UNIDAD CLINICA SAN NICOLAS"));
        verify(casoSivigilaRepository, times(1)).save(any(CasoSivigila.class));
        
        // Verificar mapeo de TipoManejo
        verify(casoSivigilaRepository).save(argThat(caso -> 
            caso.getTipoManejo() == TipoManejo.HOSPITALARIO && caso.isPacienteHospitalizado()
        ));
    }
}
