package com.corleone.tamanho.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "tamanho")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Tamanho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tam_id")
    private Integer id;

    @Column(name = "tam_nome", nullable = false, unique = true, length = 50)
    private String nome;

    @Column(name = "tam_fator_preco", nullable = false, precision = 5, scale = 2)
    private BigDecimal fatorPreco;

    @Builder.Default
    @Column(name = "tam_ativo", nullable = false)
    private Boolean ativo = true;
}