package com.rafaeldiaz.herramientaauditoriacod113.mapper;

import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class HCMapperFactory {

    private final Map<Long, IPSHCMapper> mappers;

    public HCMapperFactory(List<IPSHCMapper> allMappers) {
        this.mappers = allMappers.stream()
            .collect(Collectors.toMap(IPSHCMapper::getNitIPS, m -> m));
    }

    public IPSHCMapper obtener(Long nit) {
        return mappers.getOrDefault(nit, mappers.get(0L)); // 0L = GenericMapper
    }
}
