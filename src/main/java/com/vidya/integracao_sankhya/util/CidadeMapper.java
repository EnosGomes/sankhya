package com.vidya.integracao_sankhya.util;

import com.vidya.integracao_sankhya.controller.dto.CidadeDTO;
import com.vidya.integracao_sankhya.model.Cidade;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CidadeMapper {

    CidadeMapper INSTANCE = Mappers.getMapper(CidadeMapper.class);

    CidadeDTO toDTO(Cidade cidade);

    List<CidadeDTO> toDTOList(List<Cidade> cidades);
}