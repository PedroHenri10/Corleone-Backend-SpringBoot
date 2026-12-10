package com.corleone.estoque.entity;

import com.corleone.funcionario.entity.Funcionario;
import com.corleone.produto.entity.Produto;
import com.corleone.shared.enums.TipoMovimentacao;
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
@Table(name = "estoque")
public class Estoque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "est_id")
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pro_id", nullable = false)
    private Produto produto;

    @ManyToOne(optional = false)
    @JoinColumn(name = "fun_id", nullable = false)
    private Funcionario funcionario;

    @Enumerated(EnumType.STRING)
    @Column(name = "est_tipo", nullable = false)
    private TipoMovimentacao tipo;

    @Column(name = "est_quantidade", nullable = false, precision = 10, scale = 3)
    private BigDecimal quantidade;

    @Column(name = "est_valor_unitario", precision = 10, scale = 2)
    private BigDecimal valorUnitario;

    @Column(name = "est_documento", length = 50)
    private String documento;

    @Column(name = "est_observacao", length = 255)
    private String observacao;

    @Column(name = "est_dt_movimentacao")
    private LocalDateTime dataMovimentacao;
}