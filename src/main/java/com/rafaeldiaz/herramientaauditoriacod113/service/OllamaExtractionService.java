package com.rafaeldiaz.herramientaauditoriacod113.service;

import com.rafaeldiaz.herramientaauditoriacod113.domain.CasoSivigila;
import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.EstadoItem;
import com.rafaeldiaz.herramientaauditoriacod113.mapper.IPSHCMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class OllamaExtractionService {

    private final ChatClient chatClient;

    public OllamaExtractionService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    private static final String SYSTEM_PROMPT = """
        Eres un Auditor Médico Experto en desnutrición aguda (DNT). 
        Tu tarea es analizar el texto de una Historia Clínica y determinar el cumplimiento de los ítems del Formulario FRHCDNT.
        
        Para cada ítem solicitado, debes responder en formato JSON:
        [
          {{
            "codigo": "número del ítem",
            "estado": "SI" | "NO" | "NA",
            "hallazgo": "breve fragmento de texto que justifica la respuesta"
          }}
        ]
        
        REGLAS:
        - SI: El registro existe y cumple con el criterio clínico.
        - NO: El registro existe pero NO cumple o se menciona explícitamente que no se hizo.
        - NA: El ítem no aplica para el tipo de manejo del paciente.
        - Si no encuentras NADA sobre el ítem, no lo incluyas o márcalo como NO si es obligatorio.
        
        CONTEXTO DEL PACIENTE:
        - Nombre: {nombre}
        - Manejo: {tipoManejo}
        """;

    public List<IPSHCMapper.ItemRevisionDTO> extraerItemsNarrativos(String textoHC, CasoSivigila caso, List<String> codigosAExtraer) {
        List<IPSHCMapper.ItemRevisionDTO> resultados = new ArrayList<>();
        
        // Para no saturar el contexto, procesamos por grupos de ítems o secciones
        // Por ahora, un prompt general para los ítems solicitados
        
        String promptUsuario = String.format("""
            Analiza los siguientes ítems del FRHCDNT para este paciente: %s
            
            TEXTO DE LA HISTORIA CLÍNICA:
            ---
            %s
            ---
            
            Responde ÚNICAMENTE con una lista JSON de objetos con 'codigo', 'estado' y 'hallazgo'.
            """, String.join(", ", codigosAExtraer), textoHC.substring(0, Math.min(textoHC.length(), 10000)));

        System.out.println("[DEBUG AI] Solicitando extracción de ítems: " + String.join(", ", codigosAExtraer));
        long startTime = System.currentTimeMillis();

        try {
            String response = chatClient.prompt()
                    .system(s -> s.text(SYSTEM_PROMPT)
                            .param("nombre", caso.getPrimerNombre() + " " + caso.getPrimerApellido())
                            .param("tipoManejo", caso.getTipoManejo().toString()))
                    .user(promptUsuario)
                    .options(org.springframework.ai.ollama.api.OllamaOptions.create().withNumThread(6)) // Forzar hilos por petición
                    .call()
                    .content();

            long duration = System.currentTimeMillis() - startTime;
            System.out.println("[DEBUG AI] Respuesta recibida en " + (duration / 1000) + " segundos.");
            
            List<IPSHCMapper.ItemRevisionDTO> itemsParsed = parsearRespuestaJSON(response);
            System.out.println("[DEBUG AI] Se parsearon " + itemsParsed.size() + " ítems de la respuesta.");
            return itemsParsed;
            
        } catch (Exception e) {
            System.err.println("[ERROR AI] Fallo en extracción con Ollama: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    protected List<IPSHCMapper.ItemRevisionDTO> parsearRespuestaJSON(String rawJson) {
        List<IPSHCMapper.ItemRevisionDTO> items = new ArrayList<>();
        // Buscamos patrones JSON en el texto (por si el modelo añade charla)
        // Aceptamos espacios opcionales, comillas dobles o simples, y llaves opcionales
        Pattern pattern = Pattern.compile("\\{\\s*\"codigo\"\\s*:\\s*\"([^\"]+)\"\\s*,\\s*\"estado\"\\s*:\\s*\"([^\"]+)\"\\s*,\\s*\"hallazgo\"\\s*:\\s*\"([^\"]*)\"\\s*\\}");
        Matcher matcher = pattern.matcher(rawJson);
        
        while (matcher.find()) {
            String codigo = matcher.group(1);
            String estadoStr = matcher.group(2);
            String hallazgo = matcher.group(3);
            
            EstadoItem estado = EstadoItem.NO_REGISTRADO;
            try {
                estado = EstadoItem.valueOf(estadoStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                // Si el modelo responde algo raro
            }
            
            items.add(new IPSHCMapper.ItemRevisionDTO(codigo, estado, "[IA] " + hallazgo));
        }
        
        // Intento secundario si el primer regex falla o el modelo devuelve formato más simple
        if (items.isEmpty()) {
            // Intentar buscar pares codigo: estado sin llaves estrictas
            Pattern simplePattern = Pattern.compile("codigo[:\\s\"]+([\\d\\w.]+)[^,]*estado[:\\s\"]+(SI|NO|NA)", Pattern.CASE_INSENSITIVE);
            Matcher simpleMatcher = simplePattern.matcher(rawJson);
            while (simpleMatcher.find()) {
                String codigo = simpleMatcher.group(1);
                String estadoStr = simpleMatcher.group(2);
                items.add(new IPSHCMapper.ItemRevisionDTO(codigo, EstadoItem.valueOf(estadoStr.toUpperCase()), "[IA] Extraído de texto libre"));
            }
        }
        
        return items;
    }
}
