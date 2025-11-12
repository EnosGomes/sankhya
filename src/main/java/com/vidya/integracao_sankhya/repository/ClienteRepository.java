package com.vidya.integracao_sankhya.repository;

import com.vidya.integracao_sankhya.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByCodParc(Long codParc);

}