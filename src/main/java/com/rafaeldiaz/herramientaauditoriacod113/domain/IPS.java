package com.rafaeldiaz.herramientaauditoriacod113.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IPS {
    @Id
    private Long nit;               // nit_upgd
    private String nombre;          // nom_upgd
}
