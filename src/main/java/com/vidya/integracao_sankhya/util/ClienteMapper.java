package com.vidya.integracao_sankhya.util;

import com.vidya.integracao_sankhya.controller.dto.ClienteCadastroDTO;
import com.vidya.integracao_sankhya.controller.dto.ClienteResponseDTO;
import com.vidya.integracao_sankhya.model.Cliente;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ClienteMapper {

    ClienteMapper INSTANCE = Mappers.getMapper(ClienteMapper.class);

    @Mapping(target = "codParc", ignore = true)
    Cliente toEntity(ClienteCadastroDTO dto);

    @Mapping(source = "codParc", target = "codParc")
    @Mapping(source = "nomeParc", target = "nomeParc")
    @Mapping(source = "cgcCpf", target = "cgcCpf")
    @Mapping(source = "razaoSocial", target = "razaoSocial")
    @Mapping(source = "codCid", target = "codCid")
    @Mapping(source = "tipPessoa", target = "tipPessoa")
    @Mapping(source = "classifIcms", target = "classifIcms")
    ClienteResponseDTO toResponseDTO(Cliente cliente);

    List<ClienteResponseDTO> toResponseDTOList(List<Cliente> clientes);
}