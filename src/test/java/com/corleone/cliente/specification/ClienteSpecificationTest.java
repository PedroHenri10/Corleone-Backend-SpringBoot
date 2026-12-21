package com.corleone.cliente.specification;

import com.corleone.cliente.entity.Cliente;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ClienteSpecificationTest {

    @Test
    void valoresNulosNaoCriamPredicados() {
        assertNull(ClienteSpecification.nome(null).toPredicate(null, null, null));
        assertNull(ClienteSpecification.telefone(null).toPredicate(null, null, null));
        assertNull(ClienteSpecification.email(null).toPredicate(null, null, null));
        assertNull(ClienteSpecification.status(null).toPredicate(null, null, null));
        assertNull(ClienteSpecification.cidade(null).toPredicate(null, null, null));
        assertNull(ClienteSpecification.ativo(null).toPredicate(null, null, null));
    }

    @Test
    @SuppressWarnings("unchecked")
    void nomeTelefoneEmailEStatusUsamComparacoesEsperadas() {
        Root<Cliente> root = mock(Root.class);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        Path<String> nome = mock(Path.class);
        Path<String> telefone = mock(Path.class);
        Path<String> email = mock(Path.class);
        Path<String> status = mock(Path.class);
        Expression<String> nomeLower = mock(Expression.class);
        Expression<String> telefoneLower = mock(Expression.class);
        Expression<String> emailLower = mock(Expression.class);
        Expression<String> statusLower = mock(Expression.class);
        doReturn(nome).when(root).get("nome");
        doReturn(telefone).when(root).get("telefone1");
        doReturn(email).when(root).get("email");
        doReturn(status).when(root).get("status");
        when(builder.lower(nome)).thenReturn(nomeLower);
        when(builder.lower(telefone)).thenReturn(telefoneLower);
        when(builder.lower(email)).thenReturn(emailLower);
        when(builder.lower(status)).thenReturn(statusLower);

        ClienteSpecification.nome("Ana").toPredicate(root, mock(CriteriaQuery.class), builder);
        ClienteSpecification.telefone("999").toPredicate(root, mock(CriteriaQuery.class), builder);
        ClienteSpecification.email("ANA@EMAIL.COM").toPredicate(root, mock(CriteriaQuery.class), builder);
        ClienteSpecification.status("PREMIUM").toPredicate(root, mock(CriteriaQuery.class), builder);

        verify(builder).like(nomeLower, "%ana%");
        verify(builder).like(telefoneLower, "%999%");
        verify(builder).equal(emailLower, "ana@email.com");
        verify(builder).equal(statusLower, "premium");
    }

    @Test
    @SuppressWarnings("unchecked")
    void cidadeUsaBuscaParcialEAtivoUsaIgualdade() {
        Root<Cliente> root = mock(Root.class);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        Path<Object> endereco = mock(Path.class);
        Path<String> cidade = mock(Path.class);
        Path<Boolean> ativo = mock(Path.class);
        Expression<String> cidadeLower = mock(Expression.class);
        doReturn(endereco).when(root).get("endereco");
        doReturn(cidade).when(endereco).get("endCidade");
        doReturn(ativo).when(root).get("ativo");
        when(builder.lower(cidade)).thenReturn(cidadeLower);

        ClienteSpecification.cidade("Campinas").toPredicate(root, mock(CriteriaQuery.class), builder);
        ClienteSpecification.ativo(false).toPredicate(root, mock(CriteriaQuery.class), builder);
        ClienteSpecification.somenteAtivos().toPredicate(root, mock(CriteriaQuery.class), builder);

        verify(builder).like(cidadeLower, "%campinas%");
        verify(builder).equal(ativo, false);
        verify(builder).isTrue(ativo);
    }
}
