package com.corleone.mesa.entity;

import com.corleone.shared.enums.StatusMesa;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "mesa")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Mesa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "mes_id")
    private Integer id;

    @Column(name = "mes_numero", nullable = false, unique = true)
    private Integer numero;

    @Column(name = "mes_capacidade")
    private Integer capacidade;

    @Enumerated(EnumType.STRING)
    @Column(name = "mes_status", nullable = false)
    @Builder.Default
    private StatusMesa status = StatusMesa.LIVRE;

    @Column(name = "mes_ativo", nullable = false)
    @Builder.Default
    private Boolean ativo = true;

    @Column(name = "mes_dt_criacao", nullable = false)
    private LocalDateTime dataCriacao;

    @Column(name = "mes_dt_atualizacao", nullable = false)
    private LocalDateTime dataAtualizacao;
}
