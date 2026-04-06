package com.rafaeldiaz.herramientaauditoriacod113.service;

import com.rafaeldiaz.herramientaauditoriacod113.domain.ItemRevision;
import com.rafaeldiaz.herramientaauditoriacod113.domain.RevisionHC;
import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.EstadoItem;
import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.Semaforo;
import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.TipoManejo;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

@Service
public class FRHCDNTCalculatorService {

    private final List<ZScoreTableEntry> wfaBoys0_2 = new ArrayList<>();

    @PostConstruct
    public void init() {
        loadTable("tablas_oms/wfa_boys_0_2.csv", wfaBoys0_2);
    }

    private void loadTable(String path, List<ZScoreTableEntry> list) {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new ClassPathResource(path).getInputStream()))) {
            String line;
            br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                list.add(new ZScoreTableEntry(
                        Double.parseDouble(parts[0]),
                        Double.parseDouble(parts[1]),
                        Double.parseDouble(parts[2]),
                        Double.parseDouble(parts[3])
                ));
            }
        } catch (Exception e) {
            System.err.println("Error cargando tabla OMS: " + path);
        }
    }

    public void calcularTotalesYSemaforo(RevisionHC revision) {
        List<ItemRevision> items = revision.getItems();
        if (items == null || items.isEmpty()) return;

        revision.setPorcentajeA(calcularPorcentajeSeccion(items, "1", "31"));
        revision.setPorcentajeB(calcularPorcentajeSeccion(items, "32", "36"));

        if (revision.getTipoManejo() == TipoManejo.AMBULATORIO) {
            revision.setPorcentajeC(calcularPorcentajeSeccion(items, "37", "49"));
        } else {
            revision.setPorcentajeC(calcularPorcentajeSeccion(items, "50", "69"));
        }

        revision.setPorcentajeD(calcularPorcentajeSeccion(items, "70", "71"));

        // Calcular Global
        double suma = 0;
        int secciones = 0;
        if (revision.getPorcentajeA() != null) { suma += revision.getPorcentajeA(); secciones++; }
        if (revision.getPorcentajeB() != null) { suma += revision.getPorcentajeB(); secciones++; }
        if (revision.getPorcentajeC() != null) { suma += revision.getPorcentajeC(); secciones++; }
        if (revision.getPorcentajeD() != null) { suma += revision.getPorcentajeD(); secciones++; }

        double global = secciones > 0 ? suma / secciones : 0;
        revision.setPorcentajeGlobal(global);

        // Semáforo
        if (global >= 80) revision.setSemaforo(Semaforo.BUENO);
        else if (global >= 70) revision.setSemaforo(Semaforo.REGULAR);
        else revision.setSemaforo(Semaforo.MALO);

        // Verificación Antropométrica (P/A para varones < 2 años)
        if (revision.getCaso() != null && "M".equalsIgnoreCase(revision.getCaso().getSexo())) {
            LocalDate fn = revision.getCaso().getFechaNacimiento();
            if (fn != null) {
                Period period = Period.between(fn, LocalDate.now());
                int meses = period.getYears() * 12 + period.getMonths();
                if (meses <= 24) {
                    try {
                        double pesoActual = Double.parseDouble(revision.getCaso().getPesoActual().replace(",", "."));
                        ZScoreTableEntry entry = wfaBoys0_2.get(Math.min(meses, wfaBoys0_2.size() - 1));
                        double z = calcularZ(pesoActual, entry.L, entry.M, entry.S);
                        revision.setPuntajeZPTVerificado(String.format("%.2f", z));
                    } catch (Exception ignored) {}
                }
            }
        }
    }

    private double calcularZ(double y, double L, double M, double S) {
        if (L == 0) return Math.log(y / M) / S;
        return (Math.pow(y / M, L) - 1) / (L * S);
    }

    private Double calcularPorcentajeSeccion(List<ItemRevision> items, String inicio, String fin) {
        long totalEvaluados = items.stream()
                .filter(i -> isBetween(i.getCodigoItem(), inicio, fin))
                .filter(i -> i.getEstadoReportadoHC() == EstadoItem.SI || 
                             i.getEstadoReportadoHC() == EstadoItem.NO ||
                             i.getEstadoReportadoHC() == EstadoItem.NO_REGISTRADO)
                .count();

        long totalSI = items.stream()
                .filter(i -> isBetween(i.getCodigoItem(), inicio, fin))
                .filter(i -> i.getEstadoReportadoHC() == EstadoItem.SI)
                .count();

        if (totalEvaluados == 0) return null;
        return (double) totalSI / totalEvaluados * 100;
    }

    private boolean isBetween(String codigo, String inicio, String fin) {
        try {
            int c = Integer.parseInt(codigo);
            int i = Integer.parseInt(inicio);
            int f = Integer.parseInt(fin);
            return c >= i && c <= f;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private record ZScoreTableEntry(double x, double L, double M, double S) {}
}
