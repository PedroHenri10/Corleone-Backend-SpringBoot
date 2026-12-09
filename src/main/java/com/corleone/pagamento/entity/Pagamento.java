package com.corleone.pagamento.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "pagamento")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Pagamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "fpg_id")
    private Integer id;

    @Column(name = "fpg_nome", nullable = false, unique = true, length = 60)
    private String nome;

    @Column(name = "fpg_requer_troco", nullable = false)
    @Builder.Default
    private Boolean requerTroco = true;

    @Column(name = "fpg_ativo", nullable = false)
    @Builder.Default
    private Boolean ativo = true;

    @Column(name = "fpg_dt_criacao", nullable = false)
    private LocalDateTime dataCriacao;

    @Column(name = "fpg_dt_atualizacao", nullable = false)
    private LocalDateTime dataAtualizacao;
}
