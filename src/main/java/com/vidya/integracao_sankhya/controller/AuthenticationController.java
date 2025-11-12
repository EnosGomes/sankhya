package com.vidya.integracao_sankhya.controller;

import com.vidya.integracao_sankhya.controller.dto.LoginDTO;
import com.vidya.integracao_sankhya.controller.dto.RegistroDTO;
import com.vidya.integracao_sankhya.controller.dto.TokenResponseDTO;
import com.vidya.integracao_sankhya.service.AutenticacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    private final AutenticacaoService autenticacaoService;

    public AuthenticationController(AutenticacaoService autenticacaoService) {
        this.autenticacaoService = autenticacaoService;
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(@RequestBody @Valid RegistroDTO registroDTO) {
        autenticacaoService.registrar(registroDTO);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(@RequestBody @Valid LoginDTO loginDTO) {
        TokenResponseDTO tokenDTO = autenticacaoService.realizarLogin(loginDTO);
        return ResponseEntity.ok(tokenDTO);
    }
}
