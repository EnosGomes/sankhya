package com.vidya.integracao_sankhya.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.vidya.integracao_sankhya.controller.dto.ClienteCadastroDTO;
import com.vidya.integracao_sankhya.controller.dto.ClienteResponseDTO;
import com.vidya.integracao_sankhya.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    /**
     * Requisito 3: Buscar os dados do cliente via API baseado no CNPJ.
     */
    @GetMapping("/cnpj/{cnpj}")
    public ResponseEntity<JsonNode> buscarClientePorCnpj(@PathVariable String cnpj) {
        JsonNode dadosCliente = clienteService.buscarClientePorCnpj(cnpj);
        return ResponseEntity.ok(dadosCliente);
    }

    /**
     * Requisito 5: Cadastrar o cliente (com persistência local e integração).
     */
    @PostMapping
    public ResponseEntity<ClienteResponseDTO> cadastrarCliente(@RequestBody @Valid ClienteCadastroDTO dto) {
        ClienteResponseDTO clienteSalvo = clienteService.cadastrarCliente(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteSalvo);
    }

    /**
     * Requisito 6: Listar os clientes (com persistência local) - PAGINADO
     */
    @GetMapping
    public ResponseEntity<Page<ClienteResponseDTO>> listarClientes(
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(defaultValue = "nomeParc") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {

        Page<ClienteResponseDTO> clientes = clienteService.listarClientes(pageNumber, pageSize, sortBy, sortDirection);
        return ResponseEntity.ok(clientes);
    }
}