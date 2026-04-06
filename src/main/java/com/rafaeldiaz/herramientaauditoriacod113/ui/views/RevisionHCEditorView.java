package com.rafaeldiaz.herramientaauditoriacod113.ui.views;

import com.rafaeldiaz.herramientaauditoriacod113.domain.CasoSivigila;
import com.rafaeldiaz.herramientaauditoriacod113.domain.ItemRevision;
import com.rafaeldiaz.herramientaauditoriacod113.domain.RevisionHC;
import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.EstadoItem;
import com.rafaeldiaz.herramientaauditoriacod113.service.OllamaExtractionService;
import com.rafaeldiaz.herramientaauditoriacod113.service.PDFExtractorService;
import com.rafaeldiaz.herramientaauditoriacod113.service.RevisionHCService;
import com.rafaeldiaz.herramientaauditoriacod113.ui.MainLayout;
import com.rafaeldiaz.herramientaauditoriacod113.ui.components.ItemRevisionField;
import com.rafaeldiaz.herramientaauditoriacod113.ui.components.PacienteCard;
import com.rafaeldiaz.herramientaauditoriacod113.ui.components.SemaforoIndicator;
import com.rafaeldiaz.herramientaauditoriacod113.mapper.IPSHCMapper;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.html.IFrame;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

@PageTitle("Paso 4: Revisar FRHCDNT | Auditoría DNT")
@Route(value = "revision", layout = MainLayout.class)
public class RevisionHCEditorView extends VerticalLayout {

    private final RevisionHCService revisionService;
    private final OllamaExtractionService ollamaService;
    private final PDFExtractorService pdfExtractorService;
    private RevisionHC revisionActual;
    private List<CasoSivigila> pacientesRestantes;
    private byte[] pdfBytesActual;
    
    private final ProgressBar progressBar = new ProgressBar();
    private final Span statusLabel = new Span();
    
    private final VerticalLayout itemsContainer = new VerticalLayout();
    private final SemaforoIndicator semaforoIndicator = new SemaforoIndicator();
    private final Span porcentajeGlobalLabel = new Span();
    private final List<ItemRevisionField> fieldList = new ArrayList<>();

    public RevisionHCEditorView(RevisionHCService revisionService, OllamaExtractionService ollamaService, PDFExtractorService pdfExtractorService) {
        this.revisionService = revisionService;
        this.ollamaService = ollamaService;
        this.pdfExtractorService = pdfExtractorService;
        
        UI ui = UI.getCurrent();
        if (ui != null) {
            VaadinSession session = ui.getSession();
            if (session != null) {
                revisionActual = (RevisionHC) session.getAttribute("revisionActual");
                pacientesRestantes = (List<CasoSivigila>) session.getAttribute("pacientesRestantes");
                pdfBytesActual = (byte[]) session.getAttribute("pdfBytesActual");
            }
        }
        
        if (revisionActual == null) {
            add(new Span("No hay una revisión activa para editar."));
            return;
        }

        add(new H2("Paso 4: Revisión del Formulario FRHCDNT"));
        
        PacienteCard pacienteCard = new PacienteCard(revisionActual.getCaso());
        Details sivigilaDetails = new Details("Datos del Paciente (SIVIGILA)", pacienteCard);
        sivigilaDetails.setOpened(true);
        sivigilaDetails.setWidthFull();
        add(sivigilaDetails);
        
        // SplitLayout para PDF a la izquierda y Formulario a la derecha
        SplitLayout splitLayout = new SplitLayout();
        splitLayout.setWidthFull();
        splitLayout.setHeight("80vh");

        // Panel Izquierdo: Visor de PDF
        VerticalLayout pdfPanel = new VerticalLayout();
        pdfPanel.setPadding(false);
        pdfPanel.setSpacing(false);
        pdfPanel.setSizeFull();
        
        if (pdfBytesActual != null) {
            StreamResource resource = new StreamResource("hc_" + revisionActual.getCaso().getNumeroId() + ".pdf", 
                () -> new ByteArrayInputStream(pdfBytesActual));
            IFrame iframe = new IFrame();
            iframe.getElement().setAttribute("src", resource);
            iframe.setSizeFull();
            pdfPanel.add(iframe);
        } else if (revisionActual.getRutaPdfOriginal() != null && !revisionActual.getRutaPdfOriginal().isEmpty()) {
            pdfPanel.add(new Span("Visor de PDF (Cargar archivo para visualizar)"));
        } else {
            pdfPanel.add(new Span("No se encontró el archivo PDF para previsualizar."));
        }
        
        // Panel Derecho: Formulario
        VerticalLayout formPanel = new VerticalLayout();
        formPanel.setPadding(true);
        formPanel.setSpacing(true);
        formPanel.getStyle().set("overflow-y", "auto");
        formPanel.setHeightFull();
        
        // Panel de resultados en vivo
        HorizontalLayout summaryLayout = new HorizontalLayout(new Span("Porcentaje Global: "), porcentajeGlobalLabel, semaforoIndicator);
        summaryLayout.setAlignItems(Alignment.CENTER);
        summaryLayout.getStyle().set("padding", "10px");
        summaryLayout.getStyle().set("border", "1px solid #ccc");
        summaryLayout.getStyle().set("border-radius", "8px");
        summaryLayout.getStyle().set("position", "sticky");
        summaryLayout.getStyle().set("top", "0");
        summaryLayout.getStyle().set("background-color", "white");
        summaryLayout.getStyle().set("z-index", "10");
        summaryLayout.setWidthFull();

        // Barra de progreso y estado
        progressBar.setVisible(false);
        progressBar.setWidth("200px");
        statusLabel.setVisible(false);
        statusLabel.getStyle().set("font-size", "var(--lumo-font-size-s)");
        statusLabel.getStyle().set("color", "var(--lumo-secondary-text-color)");

        HorizontalLayout progressContainer = new HorizontalLayout(progressBar, statusLabel);
        progressContainer.setAlignItems(Alignment.CENTER);
        progressContainer.setSpacing(true);
        progressContainer.setPadding(false);
        summaryLayout.add(progressContainer);

        Button reanalizarButton = new Button("Re-analizar con IA");
        reanalizarButton.addClickListener(e -> {
            if (pdfBytesActual != null) {
                reanalizarButton.setEnabled(false);
                reanalizarButton.setText("Procesando...");
                progressBar.setValue(0);
                progressBar.setIndeterminate(false);
                progressBar.setVisible(true);
                statusLabel.setText("Iniciando extracción...");
                statusLabel.setVisible(true);

                UI currentUi = e.getSource().getUI().orElse(UI.getCurrent());
                if (currentUi == null) {
                    Notification.show("No se pudo obtener la UI actual para el procesamiento en segundo plano.");
                    reanalizarButton.setEnabled(true);
                    reanalizarButton.setText("Re-analizar con IA");
                    return;
                }

                // Ejecutamos en un hilo separado para no bloquear la UI de Vaadin durante la llamada a Ollama
                new Thread(() -> {
                    try {
                        String texto = pdfExtractorService.extraerTextoCompleto(pdfBytesActual);
                        List<ItemRevision> itemsAExtraer = revisionActual.getItems();

                        // Dividir ítems en lotes para mostrar progreso real
                        // Reducimos el tamaño del lote a 8 para hardware lento ( Sandy Bridge )
                        int batchSize = 15; // Aumentar tamaño de lote para menos overhead de red
                        List<List<ItemRevision>> batches = new ArrayList<>();
                        for (int i = 0; i < itemsAExtraer.size(); i += batchSize) {
                            batches.add(itemsAExtraer.subList(i, Math.min(i + batchSize, itemsAExtraer.size())));
                        }

                        int totalBatches = batches.size();
                        AtomicInteger completedBatches = new AtomicInteger(0);

                        // Procesar lotes en paralelo (2 concurrencias para no sobrecargar el bus de memoria)
                        ExecutorService executor = Executors.newFixedThreadPool(2);
                        List<CompletableFuture<Void>> futures = new ArrayList<>();

                        for (int i = 0; i < totalBatches; i++) {
                            final List<ItemRevision> currentBatch = batches.get(i);
                            final List<String> codigosBatch = currentBatch.stream().map(ItemRevision::getCodigoItem).toList();
                            final int batchNum = i + 1;

                            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                                try {
                                    if (currentUi != null) {
                                        currentUi.access(() -> {
                                            statusLabel.setText(String.format("Analizando lote %d de %d (en paralelo)...", batchNum, totalBatches));
                                        });
                                    }

                                    List<IPSHCMapper.ItemRevisionDTO> resultadosBatch = ollamaService.extraerItemsNarrativos(texto, revisionActual.getCaso(), codigosBatch);
                                    
                                    int done = completedBatches.incrementAndGet();

                                    if (currentUi != null) {
                                        currentUi.access(() -> {
                                            // Actualizar campos en la UI para este lote
                                            for (IPSHCMapper.ItemRevisionDTO dto : resultadosBatch) {
                                                fieldList.stream()
                                                        .filter(f -> f.getItem().getCodigoItem().equals(dto.codigoItem()))
                                                        .findFirst()
                                                        .ifPresent(f -> f.setValue(dto.estado(), dto.informacionAdicional()));
                                            }
                                            progressBar.setValue((double) done / totalBatches);
                                            statusLabel.setText(String.format("Progreso: %d%% (%d/%d lotes)", (done * 100 / totalBatches), done, totalBatches));
                                            actualizarResumen();
                                        });
                                    }
                                } catch (Exception ex) {
                                    System.err.println("[ERROR AI] Fallo en lote " + batchNum + ": " + ex.getMessage());
                                }
                            }, executor);
                            
                            futures.add(future);
                        }

                        // Esperar a que todos terminen o timeout global
                        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
                        executor.shutdown();

                        if (currentUi != null) {
                            currentUi.access(() -> {
                                Notification.show("Extracción con IA completada.");
                                reanalizarButton.setEnabled(true);
                                reanalizarButton.setText("Re-analizar con IA");
                                progressBar.setVisible(false);
                                statusLabel.setVisible(false);
                            });
                        }
                    } catch (Exception ex) {
                        if (currentUi != null) {
                            currentUi.access(() -> {
                                Notification.show("Error al extraer texto con IA: " + ex.getMessage());
                                reanalizarButton.setEnabled(true);
                                reanalizarButton.setText("Re-analizar con IA");
                                progressBar.setVisible(false);
                                statusLabel.setVisible(false);
                            });
                        }
                    }
                }).start();
            }
        });
        reanalizarButton.getStyle().set("margin-left", "auto");
        summaryLayout.add(reanalizarButton);

        formPanel.add(summaryLayout);

        setupItems();
        formPanel.add(itemsContainer);

        Button saveDraftBtn = new Button("Guardar Borrador", e -> {
            actualizarModelo();
            revisionService.guardarRevision(revisionActual);
            Notification.show("Borrador guardado");
            actualizarResumen();
        });

        Button approveBtn = new Button("Aprobar esta revisión", e -> {
            actualizarModelo();
            revisionService.aprobarRevision(revisionActual);
            Notification.show("Revisión aprobada con éxito");
            
            UI currentUi = UI.getCurrent();
            if (currentUi != null) {
                VaadinSession session = currentUi.getSession();
                if (session != null) {
                    if (pacientesRestantes != null && !pacientesRestantes.isEmpty()) {
                        // Hay más pacientes, volver a AuditarHCView
                        session.setAttribute("pacientesAauditar", new java.util.HashSet<>(pacientesRestantes));
                        currentUi.navigate(AuditarHCView.class);
                    } else {
                        // No hay más, ir al acta
                        currentUi.navigate(ActaEditorView.class);
                    }
                }
            }
        });
        approveBtn.getStyle().set("background-color", "var(--lumo-primary-color)");
        approveBtn.getStyle().set("color", "white");

        HorizontalLayout actions = new HorizontalLayout(saveDraftBtn, approveBtn);
        actions.getStyle().set("padding-bottom", "20px");
        formPanel.add(actions);
        
        splitLayout.addToPrimary(pdfPanel);
        splitLayout.addToSecondary(formPanel);
        splitLayout.setSplitterPosition(40); // 40% PDF, 60% Formulario
        
        add(splitLayout);
        
        actualizarResumen();
    }

    private void setupItems() {
        itemsContainer.removeAll();
        fieldList.clear();
        
        // Agrupar ítems por secciones
        addSeccion("Sección A: Criterios para la definición del caso", "1", "31");
        addSeccion("Sección B: Criterios para la definición de Escenario de Manejo", "32", "36");
        
        if (revisionActual.getTipoManejo() == com.rafaeldiaz.herramientaauditoriacod113.domain.enums.TipoManejo.AMBULATORIO) {
            addSeccion("Sección C: Plan de manejo AMBULATORIO", "37", "49");
        } else {
            addSeccion("Sección C: Plan de manejo HOSPITALARIO", "50", "69");
        }
        
        addSeccion("Sección D: Egreso", "70", "71");
        
        // Añadir listener para actualizar totales cuando cambie cualquier campo
        for (ItemRevisionField field : fieldList) {
            field.addValueChangeListener(e -> actualizarResumen());
        }
    }

    private void addSeccion(String titulo, String inicio, String fin) {
        VerticalLayout seccionLayout = new VerticalLayout();
        seccionLayout.setPadding(false);
        seccionLayout.setSpacing(false);
        
        // Determinar si la sección tiene algún ítem con valor
        boolean tieneValores = false;
        
        int start = Integer.parseInt(inicio);
        int end = Integer.parseInt(fin);
        
        for (ItemRevision item : revisionActual.getItems()) {
            try {
                int code = Integer.parseInt(item.getCodigoItem());
                if (code >= start && code <= end) {
                    ItemRevisionField field = new ItemRevisionField(item.getCodigoItem(), item.getDescripcion());
                    field.setValue(item);
                    fieldList.add(field);
                    seccionLayout.add(field);
                    if (item.getEstadoReportadoHC() != null && item.getEstadoReportadoHC() != EstadoItem.NA) {
                        tieneValores = true;
                    }
                }
            } catch (NumberFormatException ignored) {}
        }
        
        Details details = new Details(titulo, seccionLayout);
        details.setOpened(tieneValores); // Abrir solo si tiene valores interesantes
        details.setWidthFull();
        itemsContainer.add(details);
    }

    private void actualizarModelo() {
        for (ItemRevisionField field : fieldList) {
            field.getValue(); // Esto actualiza el modelo interno del ítem
        }
    }

    private void actualizarResumen() {
        actualizarModelo();
        revisionService.guardarRevision(revisionActual); // Recalcula totales
        porcentajeGlobalLabel.setText(String.format("%.2f%%", revisionActual.getPorcentajeGlobal() != null ? revisionActual.getPorcentajeGlobal() : 0));
        semaforoIndicator.setSemaforo(revisionActual.getSemaforo());
    }
}
