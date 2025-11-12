package com.vidya.integracao_sankhya.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Table(name = "clientes")
@Entity(name = "Cliente")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long codParc;

    private String nomeParc;

    private String cgcCpf;

    private String razaoSocial;

    private Long codCid;

    private String tipPessoa;

    private String classifIcms;

    @Column(name = "sincronizado_sankhya")
    private Boolean sincronizadoSankhya = false;

    public Cliente(String nomeParc, String cgcCpf, String razaoSocial, Long codCid, String tipPessoa, String classifIcms) {
        this.nomeParc = nomeParc;
        this.cgcCpf = cgcCpf;
        this.razaoSocial = razaoSocial;
        this.codCid = codCid;
        this.tipPessoa = tipPessoa;
        this.classifIcms = classifIcms;
        this.sincronizadoSankhya = false;
    }

    public Cliente(Long codParc, String nomeParc, String cgcCpf, String razaoSocial, Long codCid, String tipPessoa, String classifIcms) {
        this.codParc = codParc;
        this.nomeParc = nomeParc;
        this.cgcCpf = cgcCpf;
        this.razaoSocial = razaoSocial;
        this.codCid = codCid;
        this.tipPessoa = tipPessoa;
        this.classifIcms = classifIcms;
        this.sincronizadoSankhya = true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Cliente cliente = (Cliente) o;
        return Objects.equals(codParc, cliente.codParc) &&
                Objects.equals(nomeParc, cliente.nomeParc) &&
                Objects.equals(cgcCpf, cliente.cgcCpf) &&
                Objects.equals(razaoSocial, cliente.razaoSocial) &&
                Objects.equals(codCid, cliente.codCid) &&
                Objects.equals(tipPessoa, cliente.tipPessoa) &&
                Objects.equals(classifIcms, cliente.classifIcms);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codParc, nomeParc, cgcCpf, razaoSocial, codCid, tipPessoa, classifIcms);
    }

    public boolean dadosIguais(Cliente outro) {
        return Objects.equals(this.codParc, outro.codParc) &&
                Objects.equals(this.nomeParc, outro.nomeParc) &&
                Objects.equals(this.cgcCpf, outro.cgcCpf) &&
                Objects.equals(this.razaoSocial, outro.razaoSocial) &&
                Objects.equals(this.codCid, outro.codCid) &&
                Objects.equals(this.tipPessoa, outro.tipPessoa) &&
                Objects.equals(this.classifIcms, outro.classifIcms);
    }
}