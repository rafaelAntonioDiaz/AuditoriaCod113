package com.rafaeldiaz.herramientaauditoriacod113.service;

import com.rafaeldiaz.herramientaauditoriacod113.domain.CasoSivigila;
import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.EstadoItem;
import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.TipoManejo;
import com.rafaeldiaz.herramientaauditoriacod113.mapper.IPSHCMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClient.Builder;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OllamaExtractionServiceTest {

    private Builder builder;
    private ChatClient chatClient;
    private OllamaExtractionService service;

    @BeforeEach
    void setUp() {
        chatClient = mock(ChatClient.class);
        service = new OllamaExtractionService(chatClient);
    }

    @Test
    @SuppressWarnings("unchecked")
    void testExtraerItemsNarrativos_FlujoCompleto() {
        CasoSivigila caso = new CasoSivigila();
        caso.setPrimerNombre("ZEUS");
        caso.setPrimerApellido("DOG");
        caso.setTipoManejo(TipoManejo.AMBULATORIO);

        String mockJsonResponse = """
            { "codigo": "37", "estado": "SI", "hallazgo": "Antibiótico recetado" }
            """;

        // Mocks para el encadenamiento de ChatClient (Fluent API)
        ChatClient.ChatClientRequestSpec requestSpec = mock(ChatClient.ChatClientRequestSpec.class);
        ChatClient.CallResponseSpec callSpec = mock(ChatClient.CallResponseSpec.class);

        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.system(any(Consumer.class))).thenReturn(requestSpec);
        when(requestSpec.user(anyString())).thenReturn(requestSpec);
        when(requestSpec.options(any())).thenReturn(requestSpec);
        when(requestSpec.call()).thenReturn(callSpec);
        when(callSpec.content()).thenReturn(mockJsonResponse);

        List<IPSHCMapper.ItemRevisionDTO> resultados = service.extraerItemsNarrativos(
            "Texto de la historia clínica", caso, Arrays.asList("37"));

        assertNotNull(resultados);
        assertEquals(1, resultados.size());
        assertEquals("37", resultados.get(0).codigoItem());
        assertEquals(EstadoItem.SI, resultados.get(0).estado());
    }

    @Test
    void testParsearRespuestaJSON_FormatosVariados() {
        String rawJson = """
            Aquí tienes los hallazgos:
            { "codigo": "1", "estado": "SI", "hallazgo": "Peso 3500g" }
            { "codigo": "2", "estado": "NO", "hallazgo": "No registra talla" }
            También encontré:
            {"codigo":"37","estado":"NA","hallazgo":"No aplica manejo ambulatorio"}
            """;
            
        List<IPSHCMapper.ItemRevisionDTO> items = service.parsearRespuestaJSON(rawJson);
        
        assertEquals(3, items.size());
        assertEquals("1", items.get(0).codigoItem());
        assertEquals(EstadoItem.SI, items.get(0).estado());
        assertTrue(items.get(0).informacionAdicional().contains("Peso 3500g"));
        
        assertEquals("2", items.get(1).codigoItem());
        assertEquals(EstadoItem.NO, items.get(1).estado());
        
        assertEquals("37", items.get(2).codigoItem());
        assertEquals(EstadoItem.NA, items.get(2).estado());
    }

    @Test
    void testParsearRespuestaJSON_EstadoInvalido() {
        String rawJson = "{ \"codigo\": \"1\", \"estado\": \"CUALQUIER_COSA\", \"hallazgo\": \"test\" }";
        
        List<IPSHCMapper.ItemRevisionDTO> items = service.parsearRespuestaJSON(rawJson);
        
        assertEquals(1, items.size());
        assertEquals(EstadoItem.NO_REGISTRADO, items.get(0).estado(), "Debe caer en NO_REGISTRADO si el estado es inválido");
    }

    @Test
    @SuppressWarnings("unchecked")
    void testExtraerItemsNarrativos_ErrorManejo() {
        CasoSivigila caso = new CasoSivigila();
        caso.setPrimerNombre("ERROR");
        caso.setPrimerApellido("TEST");
        caso.setTipoManejo(TipoManejo.HOSPITALARIO);

        when(chatClient.prompt()).thenThrow(new RuntimeException("Ollama offline"));

        List<IPSHCMapper.ItemRevisionDTO> resultados = service.extraerItemsNarrativos(
            "Texto", caso, Arrays.asList("50"));

        assertNotNull(resultados);
        assertTrue(resultados.isEmpty());
    }
}
