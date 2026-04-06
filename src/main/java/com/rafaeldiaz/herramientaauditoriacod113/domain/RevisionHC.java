package com.rafaeldiaz.herramientaauditoriacod113.domain;

import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.EstadoRevision;
import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.Semaforo;
import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.TipoManejo;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
public class RevisionHC {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private SesionAuditoria sesion;

    @OneToOne
    private CasoSivigila caso;

    @Enumerated(EnumType.STRING)
    private TipoManejo tipoManejo;

    @Enumerated(EnumType.STRING)
    private EstadoRevision estado;

    @OneToMany(mappedBy = "revision", cascade = CascadeType.ALL)
    @OrderBy("codigoItem ASC")
    private List<ItemRevision> items;

    // Sección de verificación del equipo
    private String puntajeZPTVerificado;
    private String clasificacionAntropometricaVerificada;
    private Boolean coincideClasificacionHC;

    // Totales calculados
    private Integer totalItemsSA;
    private Integer totalItemsNA;
    private Double porcentajeA;
    private Integer totalItemsSB;
    private Double porcentajeB;
    private Integer totalItemsSC;
    private Double porcentajeC;
    private Integer totalItemsSD;
    private Double porcentajeD;
    private Double porcentajeGlobal;

    @Enumerated(EnumType.STRING)
    private Semaforo semaforo;

    private String rutaPdfOriginal;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaAprobacion;
}
