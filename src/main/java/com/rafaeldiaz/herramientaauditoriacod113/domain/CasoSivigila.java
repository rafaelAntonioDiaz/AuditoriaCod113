package com.rafaeldiaz.herramientaauditoriacod113.domain;

import com.rafaeldiaz.herramientaauditoriacod113.domain.enums.TipoManejo;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Data
public class CasoSivigila {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identificación del paciente (desde SIVIGILA)
    private String tipoId;         // tip_ide_
    private String numeroId;       // num_ide_
    private String primerNombre;   // pri_nom_
    private String segundoNombre;  // seg_nom_
    private String primerApellido; // pri_ape_
    private String segundoApellido;// seg_ape_
    private LocalDate fechaNacimiento; // fecha_nto_
    private String sexo;           // sexo_
    private String eapb;           // cod_ase_
    private String tipoAfiliacion; // tip_ss_

    // Datos clínicos del SIVIGILA
    private String diagnosticoMedico;     // diag_medic
    private LocalDate fechaNotificacion;  // fec_not
    private String zscorePT;             // zscore_pt
    private String zscoreTE;             // zscore_te
    private Integer clasificacionPeso;   // clas_peso
    private Integer clasificacionTalla;  // clas_talla
    private String pesoActual;           // peso_act
    private String tallaActual;          // talla_act
    private String perimetroBraquial;    // per_braqui
    private Integer edema;               // edema
    private boolean pacienteHospitalizado; // pac_hos_
    
    @Enumerated(EnumType.STRING)
    private TipoManejo tipoManejo;       // tipo_manej

    @ManyToOne
    private IPS ips;

    @ManyToOne
    private SesionAuditoria sesion;

    private String nombreMadre;
    private String idMadre;

    private boolean seleccionadoParaAuditoria;
}
