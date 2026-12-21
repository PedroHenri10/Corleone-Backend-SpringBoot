package com.corleone.config;

import com.corleone.auditoria.listener.AuditoriaHibernateListener;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.event.service.spi.EventListenerRegistry;
import org.hibernate.event.spi.EventType;
import org.hibernate.service.spi.SessionFactoryServiceRegistry;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class HibernateAuditoriaConfigTest {

    @Test
    void registraListenerNosTresEventosDeAuditoria() {
        EntityManagerFactory entityManagerFactory = mock(EntityManagerFactory.class);
        AuditoriaHibernateListener listener = mock(AuditoriaHibernateListener.class);
        SessionFactoryImplementor sessionFactory = mock(SessionFactoryImplementor.class);
        SessionFactoryServiceRegistry serviceRegistry = mock(SessionFactoryServiceRegistry.class);
        EventListenerRegistry eventListenerRegistry = mock(EventListenerRegistry.class);
        when(entityManagerFactory.unwrap(SessionFactoryImplementor.class)).thenReturn(sessionFactory);
        when(sessionFactory.getServiceRegistry()).thenReturn(serviceRegistry);
        when(serviceRegistry.requireService(EventListenerRegistry.class)).thenReturn(eventListenerRegistry);

        new HibernateAuditoriaConfig(entityManagerFactory, listener).registrarListeners();

        verify(eventListenerRegistry).appendListeners(EventType.POST_INSERT, listener);
        verify(eventListenerRegistry).appendListeners(EventType.POST_UPDATE, listener);
        verify(eventListenerRegistry).appendListeners(EventType.POST_DELETE, listener);
    }
}
