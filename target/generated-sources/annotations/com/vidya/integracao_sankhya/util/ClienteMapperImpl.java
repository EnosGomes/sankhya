package com.vidya.integracao_sankhya.util;

import com.vidya.integracao_sankhya.controller.dto.ClienteCadastroDTO;
import com.vidya.integracao_sankhya.controller.dto.ClienteResponseDTO;
import com.vidya.integracao_sankhya.model.Cliente;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-11-10T00:27:49-0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 25 (Oracle Corporation)"
)
@Component
public class ClienteMapperImpl implements ClienteMapper {

    @Override
    public Cliente toEntity(ClienteCadastroDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Cliente cliente = new Cliente();

        cliente.setNomeParc( dto.nomeParc() );
        cliente.setCgcCpf( dto.cgcCpf() );
        cliente.setRazaoSocial( dto.razaoSocial() );
        cliente.setCodCid( dto.codCid() );
        cliente.setTipPessoa( dto.tipPessoa() );
        cliente.setClassifIcms( dto.classifIcms() );

        return cliente;
    }

    @Override
    public ClienteResponseDTO toResponseDTO(Cliente cliente) {
        if ( cliente == null ) {
            return null;
        }

        Long codParc = null;
        String nomeParc = null;
        String cgcCpf = null;
        String razaoSocial = null;
        Long codCid = null;
        String tipPessoa = null;
        String classifIcms = null;

        codParc = cliente.getCodParc();
        nomeParc = cliente.getNomeParc();
        cgcCpf = cliente.getCgcCpf();
        razaoSocial = cliente.getRazaoSocial();
        codCid = cliente.getCodCid();
        tipPessoa = cliente.getTipPessoa();
        classifIcms = cliente.getClassifIcms();

        ClienteResponseDTO clienteResponseDTO = new ClienteResponseDTO( codParc, nomeParc, cgcCpf, razaoSocial, codCid, tipPessoa, classifIcms );

        return clienteResponseDTO;
    }

    @Override
    public List<ClienteResponseDTO> toResponseDTOList(List<Cliente> clientes) {
        if ( clientes == null ) {
            return null;
        }

        List<ClienteResponseDTO> list = new ArrayList<ClienteResponseDTO>( clientes.size() );
        for ( Cliente cliente : clientes ) {
            list.add( toResponseDTO( cliente ) );
        }

        return list;
    }
}
