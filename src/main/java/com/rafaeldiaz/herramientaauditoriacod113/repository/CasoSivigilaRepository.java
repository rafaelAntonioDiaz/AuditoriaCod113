package com.rafaeldiaz.herramientaauditoriacod113.repository;

import com.rafaeldiaz.herramientaauditoriacod113.domain.CasoSivigila;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CasoSivigilaRepository extends JpaRepository<CasoSivigila, Long> {
    List<CasoSivigila> findByIpsNit(Long nit);
}
