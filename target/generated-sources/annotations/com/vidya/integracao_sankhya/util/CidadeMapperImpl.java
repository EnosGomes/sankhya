package com.vidya.integracao_sankhya.util;

import com.vidya.integracao_sankhya.controller.dto.CidadeDTO;
import com.vidya.integracao_sankhya.model.Cidade;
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
public class CidadeMapperImpl implements CidadeMapper {

    @Override
    public CidadeDTO toDTO(Cidade cidade) {
        if ( cidade == null ) {
            return null;
        }

        Long codCid = null;
        String nomeCid = null;

        codCid = cidade.getCodCid();
        nomeCid = cidade.getNomeCid();

        CidadeDTO cidadeDTO = new CidadeDTO( codCid, nomeCid );

        return cidadeDTO;
    }

    @Override
    public List<CidadeDTO> toDTOList(List<Cidade> cidades) {
        if ( cidades == null ) {
            return null;
        }

        List<CidadeDTO> list = new ArrayList<CidadeDTO>( cidades.size() );
        for ( Cidade cidade : cidades ) {
            list.add( toDTO( cidade ) );
        }

        return list;
    }
}
