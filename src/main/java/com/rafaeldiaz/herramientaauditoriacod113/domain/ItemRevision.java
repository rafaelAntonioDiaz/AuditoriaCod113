package com.rafaeldiaz.herramientaauditoriacod113.domain;

import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.EstadoItem;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class ItemRevision {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private RevisionHC revision;

    private String codigoItem;
    @Lob
    private String descripcion;

    @Enumerated(EnumType.STRING)
    private EstadoItem estadoReportadoHC;

    @Lob
    private String informacionAdicional;
    private boolean noRegistrado;
    private boolean editadoManualmente;
}
