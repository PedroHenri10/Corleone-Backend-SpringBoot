package com.corleone.dashboard.repository;

import com.corleone.pedido.entity.Pedido;
import com.corleone.shared.enums.StatusCaixa;
import com.corleone.shared.enums.StatusEntrega;
import com.corleone.shared.enums.StatusMesa;
import com.corleone.shared.enums.StatusPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface DashboardRepository extends JpaRepository<Pedido, Integer> {

    @Query("""
            select count(p), coalesce(sum(p.total), 0)
            from Pedido p
            where p.status = com.corleone.shared.enums.StatusPedido.FINALIZADO
              and p.dataCriacao >= :inicio
              and p.dataCriacao < :fim
            """)
    List<Object[]> somarVendasFinalizadas(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("""
            select p.status, count(p)
            from Pedido p
            where p.dataCriacao >= :inicio
              and p.dataCriacao < :fim
            group by p.status
            order by p.status
            """)
    List<Object[]> contarPedidosPorStatus(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query(value = """
            select p.pro_id as produtoId,
                   p.pro_nome as produto,
                   coalesce(sum(i.ipd_quantidade), 0) as quantidade,
                   coalesce(sum(i.ipd_subtotal), 0) as valor
            from item_pedido i
            inner join pedido ped on ped.ped_id = i.ped_id
            inner join produto p on p.pro_id = i.pro_id
            where ped.ped_status = 'FINALIZADO'
              and ped.ped_dt_criacao >= :inicio
              and ped.ped_dt_criacao < :fim
            group by p.pro_id, p.pro_nome
            order by quantidade desc, p.pro_id asc
            limit :limite
            """, nativeQuery = true)
    List<Object[]> listarProdutosMaisVendidos(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim,
            @Param("limite") int limite);

    @Query(value = """
            select date_format(ped.ped_dt_criacao, :formato) as periodo,
                   count(*) as quantidadePedidos,
                   coalesce(sum(ped.ped_total), 0) as valorTotal
            from pedido ped
            where ped.ped_status = 'FINALIZADO'
              and ped.ped_dt_criacao >= :inicio
              and ped.ped_dt_criacao < :fim
            group by date_format(ped.ped_dt_criacao, :formato)
            order by periodo
            """, nativeQuery = true)
    List<Object[]> listarVendasPorPeriodo(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim,
            @Param("formato") String formato);

    @Query(value = """
            select pag.fpg_id as pagamentoId,
                   coalesce(pag.fpg_nome, 'Sem pagamento') as pagamento,
                   count(*) as quantidadePedidos,
                   coalesce(sum(ped.ped_total), 0) as valorTotal
            from pedido ped
            left join pagamento pag on pag.fpg_id = ped.fpg_id
            where ped.ped_status = 'FINALIZADO'
              and ped.ped_dt_criacao >= :inicio
              and ped.ped_dt_criacao < :fim
            group by pag.fpg_id, pag.fpg_nome
            order by valorTotal desc, pagamento asc
            """, nativeQuery = true)
    List<Object[]> listarVendasPorPagamento(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);

    @Query("""
            select count(c)
            from Cliente c
            where c.ativo = true
              and c.dataCriacao >= :inicio
              and c.dataCriacao < :fim
            """)
    long contarClientesCadastrados(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("""
            select ea.produto.id, ea.produto.nome, ea.quantidade, ea.produto.estoqueMinimo
            from EstoqueAtual ea
            where ea.produto.estoqueMinimo is not null
              and ea.quantidade <= ea.produto.estoqueMinimo
            order by ea.quantidade asc, ea.produto.id asc
            """)
    List<Object[]> listarEstoqueBaixo();

    @Query("""
            select coalesce(sum(l.valor), 0)
            from LancamentoCaixa l
            where l.tipo in (
                com.corleone.shared.enums.TipoLancamentoCaixa.ENTRADA,
                com.corleone.shared.enums.TipoLancamentoCaixa.SUPRIMENTO
            )
              and l.data >= :inicio
              and l.data < :fim
            """)
    BigDecimal somarEntradasCaixa(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("""
            select coalesce(sum(l.valor), 0)
            from LancamentoCaixa l
            where l.tipo in (
                com.corleone.shared.enums.TipoLancamentoCaixa.SAIDA,
                com.corleone.shared.enums.TipoLancamentoCaixa.SANGRIA
            )
              and l.data >= :inicio
              and l.data < :fim
            """)
    BigDecimal somarSaidasCaixa(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    long countByStatus(StatusPedido status);

    @Query("""
            select count(c)
            from Caixa c
            where c.status = :status
            """)
    long contarCaixasPorStatus(@Param("status") StatusCaixa status);

    @Query("""
            select count(e)
            from Entrega e
            where e.status = :status
            """)
    long contarEntregasPorStatus(@Param("status") StatusEntrega status);

    @Query("""
            select count(m)
            from Mesa m
            where m.ativo = true
              and m.status = :status
            """)
    long contarMesasAtivasPorStatus(@Param("status") StatusMesa status);
}
