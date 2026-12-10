package com.corleone.estoque.entity;

import com.corleone.produto.entity.Produto;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "estoque_atual")
public class EstoqueAtual {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "eat_id")
    private Integer id;

    @OneToOne(optional = false)
    @JoinColumn(name = "pro_id", nullable = false, unique = true)
    private Produto produto;

    @Builder.Default
    @Column(name = "eat_quantidade", nullable = false, precision = 10, scale = 3)
    private BigDecimal quantidade = BigDecimal.ZERO;

    @Column(name = "eat_dt_atualizacao")
    private LocalDateTime dataAtualizacao;
}
