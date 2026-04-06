package com.rafaeldiaz.herramientaauditoriacod113.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class HCMapperFactoryTest {

    private HCMapperFactory factory;
    private IPSHCMapper mapper1;
    private IPSHCMapper mapper2;
    private IPSHCMapper genericMapper;

    @BeforeEach
    void setUp() {
        mapper1 = Mockito.mock(IPSHCMapper.class);
        when(mapper1.getNitIPS()).thenReturn(111L);

        mapper2 = Mockito.mock(IPSHCMapper.class);
        when(mapper2.getNitIPS()).thenReturn(222L);

        genericMapper = Mockito.mock(IPSHCMapper.class);
        when(genericMapper.getNitIPS()).thenReturn(0L);

        List<IPSHCMapper> allMappers = Arrays.asList(mapper1, mapper2, genericMapper);
        factory = new HCMapperFactory(allMappers);
    }

    @Test
    void testObtenerMapperEspecifico() {
        IPSHCMapper result = factory.obtener(111L);
        assertEquals(mapper1, result);
        assertEquals(111L, result.getNitIPS());
    }

    @Test
    void testObtenerMapperGenericoSiNoExisteEspecifico() {
        IPSHCMapper result = factory.obtener(999L);
        assertEquals(genericMapper, result);
        assertEquals(0L, result.getNitIPS());
    }

    @Test
    void testObtenerMapperGenericoConNitCero() {
        IPSHCMapper result = factory.obtener(0L);
        assertEquals(genericMapper, result);
    }
}
