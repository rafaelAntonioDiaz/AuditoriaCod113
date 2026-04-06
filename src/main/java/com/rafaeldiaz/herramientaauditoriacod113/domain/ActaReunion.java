package com.rafaeldiaz.herramientaauditoriacod113.domain;

import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.EstadoRevision;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Entity
@Data
public class ActaReunion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private SesionAuditoria sesion;

    private Integer numeroActa;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private String lugar;

    @Lob
    private String textoConclusiones;
    @Lob
    private String textoPlanMejora;
    @Lob
    private String textoCompromisos;

    @Enumerated(EnumType.STRING)
    private EstadoRevision estado;

    private LocalDateTime fechaAprobacion;
}
