package com.vidya.integracao_sankhya.repository;

import com.vidya.integracao_sankhya.controller.dto.CidadeDTO;
import com.vidya.integracao_sankhya.model.Cidade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CidadeRepository extends JpaRepository<Cidade, Long> {

    /**
     * Busca paginada direto para DTO - EVITA SELECT N+1 e mapping desnecessário
     * Performance: Consulta única ao banco retornando apenas os campos necessários
     */
    @Query("SELECT new com.vidya.integracao_sankhya.controller.dto.CidadeDTO(c.codCid, c.nomeCid) " +
            "FROM Cidade c")
    Page<CidadeDTO> findAllCidadesDTO(Pageable pageable);

}