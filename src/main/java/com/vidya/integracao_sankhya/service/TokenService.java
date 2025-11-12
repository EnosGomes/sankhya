package com.vidya.integracao_sankhya.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.vidya.integracao_sankhya.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class TokenService {

    @Value("${jwt.secret}")
    private String secret;

    private static final String ISSUER = "integracao-sankhya-api";
    private static final long EXPIRATION_HOURS = 8;

    /**
     * Gera um token JWT para o usuário fornecido.
     *
     * @param usuario O usuário para o qual o token será gerado.
     * @return O token JWT gerado.
     * @throws RuntimeException Se houver um erro na criação do token.
     */
    public String gerarToken(Usuario usuario){
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            return JWT.create()
                    .withIssuer(ISSUER)
                    .withSubject(usuario.getUsername())
                    .withIssuedAt(Instant.now())
                    .withExpiresAt(Instant.now().plus(EXPIRATION_HOURS, ChronoUnit.HOURS))
                    .sign(algorithm);
        } catch (JWTCreationException e){
            throw new RuntimeException("Erro ao gerar token JWT", e);
        }
    }

    /**
     * Extrai o 'subject' (login do usuário) de um token JWT.
     *
     * @param tokenJWT O token JWT a ser validado e decodificado.
     * @return O 'subject' (login) do token.
     * @throws RuntimeException Se o token for inválido ou expirado.
     */
    public String getSubject(String tokenJWT){
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            return JWT.require(algorithm)
                    .withIssuer(ISSUER)
                    .build()
                    .verify(tokenJWT)
                    .getSubject();
        } catch (JWTVerificationException e) {
            throw new RuntimeException("Token JWT inválido ou expirado!", e);
        }
    }
}
