package com.vidya.integracao_sankhya.controller;

import com.vidya.integracao_sankhya.controller.dto.CidadeDTO;
import com.vidya.integracao_sankhya.service.CidadeService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cidades")
public class CidadeController {

    private final CidadeService cidadeService;

    public CidadeController(CidadeService cidadeService) {
        this.cidadeService = cidadeService;
    }

    /**
     * Requisito 4: Listar Cidades (com persistência local) - PAGINADO
     */
    @GetMapping
    public ResponseEntity<Page<CidadeDTO>> listarCidades(
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(defaultValue = "nomeCid") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {

        Page<CidadeDTO> cidades = cidadeService.listarCidades(pageNumber, pageSize, sortBy, sortDirection);
        return ResponseEntity.ok(cidades);
    }

}