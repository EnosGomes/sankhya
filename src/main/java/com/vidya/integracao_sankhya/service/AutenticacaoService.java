package com.vidya.integracao_sankhya.service;

import com.vidya.integracao_sankhya.controller.dto.LoginDTO;
import com.vidya.integracao_sankhya.controller.dto.RegistroDTO;
import com.vidya.integracao_sankhya.controller.dto.TokenResponseDTO;
import com.vidya.integracao_sankhya.model.Usuario;
import com.vidya.integracao_sankhya.repository.UsuarioRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import com.vidya.integracao_sankhya.exception.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AutenticacaoService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public AutenticacaoService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, TokenService tokenService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    /**
     * Registra um novo usuário no sistema.
     *
     * @param registroDTO DTO contendo as informações de login e senha do novo usuário.
     * @throws BusinessException Se o login já estiver em uso.
     */
    @Transactional
    public void registrar(RegistroDTO registroDTO) {
        if (usuarioRepository.findByLogin(registroDTO.login()) != null) {
            throw new BusinessException("Usuário com o login '" + registroDTO.login() + "' já existe.");
        }

        String senhaCriptografada = passwordEncoder.encode(registroDTO.senha());
        Usuario novoUsuario = new Usuario(registroDTO.login(), senhaCriptografada);
        usuarioRepository.save(novoUsuario);
    }

    /**
     * Realiza o login do usuário e gera um token JWT.
     *
     * @param loginDTO DTO contendo as credenciais do usuário.
     * @return TokenResponseDTO contendo o token JWT gerado.
     */
    public TokenResponseDTO realizarLogin(LoginDTO loginDTO) {
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                loginDTO.login(),
                loginDTO.senha()
        );

        Authentication authentication = authenticationManager.authenticate(authenticationToken);
        Usuario usuario = (Usuario) authentication.getPrincipal();
        String token = tokenService.gerarToken(usuario);

        return new TokenResponseDTO(token);
    }
}
