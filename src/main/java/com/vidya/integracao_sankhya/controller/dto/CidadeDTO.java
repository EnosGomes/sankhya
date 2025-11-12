package com.vidya.integracao_sankhya.controller.dto;

public record CidadeDTO(Long codCid, String nomeCid) {

    public CidadeDTO(Long codCid, String nomeCid) {
        this.codCid = codCid;
        this.nomeCid = nomeCid;
    }

}
