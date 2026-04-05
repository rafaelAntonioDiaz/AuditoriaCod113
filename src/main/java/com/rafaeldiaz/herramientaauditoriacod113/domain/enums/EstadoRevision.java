package com.rafaeldiaz.herramientaauditoriacod113.domain.enums;

public enum EstadoRevision {
    BORRADOR,       // extraído, pendiente de aprobación
    APROBADO,       // el auditor revisó y aprobó
    EN_PROGRESO,    // sesión en curso
    COMPLETADA      // sesión finalizada
}
