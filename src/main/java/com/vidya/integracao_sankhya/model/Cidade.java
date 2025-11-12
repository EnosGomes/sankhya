package com.vidya.integracao_sankhya.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(name = "cidades")
@Entity(name = "Cidade")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Cidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long codCid;

    private String nomeCid;

    public Cidade(Long codCid, String nomeCid) {
        this.codCid = codCid;
        this.nomeCid = nomeCid;
    }
}