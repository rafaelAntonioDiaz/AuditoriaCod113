package com.rafaeldiaz.herramientaauditoriacod113.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PDFExtractorService {

    /**
     * Extrae el texto completo del PDF página por página.
     * Retorna un mapa: número de página → texto.
     */
    public Map<Integer, String> extraerTextoPorPagina(byte[] pdfBytes) throws IOException {
        Map<Integer, String> resultado = new LinkedHashMap<>();
        try (PDDocument doc = Loader.loadPDF(pdfBytes)) {
            PDFTextStripper stripper = new PDFTextStripper();
            for (int p = 1; p <= doc.getNumberOfPages(); p++) {
                stripper.setStartPage(p);
                stripper.setEndPage(p);
                resultado.put(p, stripper.getText(doc));
            }
        }
        return resultado;
    }

    /**
     * Texto completo del PDF como un solo String.
     */
    public String extraerTextoCompleto(byte[] pdfBytes) throws IOException {
        return extraerTextoPorPagina(pdfBytes).values()
               .stream().collect(Collectors.joining("\n"));
    }
}
