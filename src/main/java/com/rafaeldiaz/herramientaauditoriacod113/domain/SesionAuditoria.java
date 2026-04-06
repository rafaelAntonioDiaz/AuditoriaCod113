package com.rafaeldiaz.herramientaauditoriacod113.domain;

import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.EstadoRevision;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Entity
@Data
public class SesionAuditoria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombreAuditoria;
    private LocalDate fechaInicio;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private String nombreAuditor;
    private String archivoSivigilaOriginal;

    @ManyToOne
    private IPS ipsAuditada;

    @Enumerated(EnumType.STRING)
    private EstadoRevision estado;

    private String rutaFotoEvidencia;
    private String rutaFotoAsistencia;

    @OneToMany(mappedBy = "sesion", cascade = CascadeType.ALL)
    private List<RevisionHC> revisiones;

    @OneToOne(mappedBy = "sesion", cascade = CascadeType.ALL)
    private ActaReunion acta;
}
