package com.corleone.auditoria.specification;

import com.corleone.auditoria.dto.SessaoUsuarioFilter;
import com.corleone.auditoria.entity.SessaoUsuario;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SessaoUsuarioSpecificationTest {

    @Test
    void filtroNuloOuSemAtivaNaoRestringeOEstado() {
        Consulta consulta = consulta();

        executar(SessaoUsuarioSpecification.filtrar(null), consulta);
        assertEquals(0, consulta.quantidade);

        consulta = consulta();
        SessaoUsuarioFilter filtro = new SessaoUsuarioFilter();
        executar(SessaoUsuarioSpecification.filtrar(filtro), consulta);

        assertEquals(0, consulta.quantidade);
        verify(consulta.builder, never()).equal(any(), any());
    }

    @Test
    @SuppressWarnings("unchecked")
    void filtraUsuarioESessaoEncerrada() {
        Consulta consulta = consulta();
        Path<Object> usuario = mock(Path.class);
        Path<Object> usuarioId = mock(Path.class);
        Path<Object> ativa = mock(Path.class);
        when(consulta.root.get("usuario")).thenReturn(usuario);
        when(usuario.get("id")).thenReturn(usuarioId);
        when(consulta.root.get("ativa")).thenReturn(ativa);
        SessaoUsuarioFilter filtro = new SessaoUsuarioFilter();
        filtro.setUsuarioId(4);
        filtro.setAtiva(false);

        executar(SessaoUsuarioSpecification.filtrar(filtro), consulta);

        assertEquals(2, consulta.quantidade);
        verify(consulta.builder).equal(usuarioId, 4);
        verify(consulta.builder).equal(ativa, false);
    }

    @SuppressWarnings("unchecked")
    private static void executar(Specification<SessaoUsuario> specification, Consulta consulta) {
        specification.toPredicate(consulta.root, mock(CriteriaQuery.class), consulta.builder);
    }

    @SuppressWarnings("unchecked")
    private static Consulta consulta() {
        Consulta consulta = new Consulta();
        consulta.root = mock(jakarta.persistence.criteria.Root.class);
        consulta.builder = mock(CriteriaBuilder.class);
        when(consulta.builder.and(any(Predicate[].class))).thenAnswer(invocacao -> {
            consulta.quantidade = invocacao.getArguments().length;
            return mock(Predicate.class);
        });
        return consulta;
    }

    private static final class Consulta {
        private jakarta.persistence.criteria.Root<SessaoUsuario> root;
        private CriteriaBuilder builder;
        private int quantidade = -1;
    }
}
