package com.rafaeldiaz.herramientaauditoriacod113.service;

import com.rafaeldiaz.herramientaauditoriacod113.domain.ActaReunion;
import com.rafaeldiaz.herramientaauditoriacod113.domain.SesionAuditoria;
import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.EstadoRevision;
import com.rafaeldiaz.herramientaauditoriacod113.repository.ActaReunionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ActaReunionService {

    private final ActaReunionRepository actaRepository;

    @Transactional
    public ActaReunion obtenerOCrearActa(SesionAuditoria sesion) {
        if (sesion.getActa() != null) {
            return sesion.getActa();
        }

        ActaReunion acta = new ActaReunion();
        acta.setSesion(sesion);
        acta.setFecha(sesion.getFechaInicio());
        acta.setHoraInicio(sesion.getHoraInicio());
        acta.setHoraFin(sesion.getHoraFin());
        if (sesion.getIpsAuditada() != null) {
            acta.setLugar(sesion.getIpsAuditada().getNombre());
        }
        acta.setEstado(EstadoRevision.BORRADOR);
        
        // Plantillas por defecto
        acta.setTextoConclusiones("Se realizó la auditoría de adherencia a la resolución 2350 de 2020...");
        acta.setTextoPlanMejora("La IPS debe fortalecer el registro de...");
        acta.setTextoCompromisos("1. Socializar resultados con el equipo asistencial.\n2. Remitir plan de mejora en 5 días hábiles.");

        return actaRepository.save(acta);
    }

    @Transactional
    public void guardarActa(ActaReunion acta) {
        actaRepository.save(acta);
    }

    @Transactional
    public void aprobarActa(ActaReunion acta) {
        acta.setEstado(EstadoRevision.APROBADO);
        acta.setFechaAprobacion(LocalDateTime.now());
        actaRepository.save(acta);
    }
}
