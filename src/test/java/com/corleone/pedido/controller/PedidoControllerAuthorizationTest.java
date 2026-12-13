package com.corleone.pedido.controller;

import com.corleone.pedido.docs.PedidoApi;
import com.corleone.pedido.service.PedidoService;
import com.corleone.shared.enums.StatusPedido;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class PedidoControllerAuthorizationTest {

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void edicaoNaoConcedePermissaoParaEncerrarPedido() {
        try (var context = new AnnotationConfigApplicationContext(Config.class)) {
            var controller = context.getBean(PedidoApi.class);
            var service = context.getBean(PedidoService.class);
            autenticar("PEDIDO_EDITAR");

            controller.alterarStatus(1, StatusPedido.EM_PREPARO);
            assertThrows(AccessDeniedException.class, () -> controller.alterarStatus(1, StatusPedido.CANCELADO));
            assertThrows(AccessDeniedException.class, () -> controller.alterarStatus(1, StatusPedido.FINALIZADO));
            verify(service).alterarStatus(1, StatusPedido.EM_PREPARO);
            verifyNoMoreInteractions(service);
        }
    }

    @Test
    void permissaoDeCancelamentoHabilitaOperacoesEquivalentes() {
        try (var context = new AnnotationConfigApplicationContext(Config.class)) {
            var controller = context.getBean(PedidoApi.class);
            autenticar("PEDIDO_CANCELAR");

            controller.alterarStatus(1, StatusPedido.CANCELADO);
            controller.cancelar(1);

            var service = context.getBean(PedidoService.class);
            verify(service).alterarStatus(1, StatusPedido.CANCELADO);
            verify(service).cancelar(1);
        }
    }

    private void autenticar(String authority) {
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                "usuario-de-teste", null, AuthorityUtils.createAuthorityList(authority)));
        SecurityContextHolder.setContext(context);
    }

    @Configuration(proxyBeanMethods = false)
    @EnableMethodSecurity
    static class Config {

        @Bean
        PedidoService pedidoService() {
            return mock(PedidoService.class);
        }

        @Bean
        PedidoController pedidoController(PedidoService service) {
            return new PedidoController(service);
        }
    }
}
