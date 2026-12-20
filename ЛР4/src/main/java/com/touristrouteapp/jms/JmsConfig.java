package com.touristrouteapp.jms;

import jakarta.jms.ConnectionFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jms.ConnectionFactoryUnwrapper;
import org.springframework.boot.jms.autoconfigure.DefaultJmsListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;

@Configuration(proxyBeanMethods = false)
public class JmsConfig {

    @Bean
    public DefaultJmsListenerContainerFactory
    jmsListenerContainerFactory(
            ConnectionFactory connectionFactory,
            DefaultJmsListenerContainerFactoryConfigurer configurer,
            @Value("${spring.jms.client-id:touristroute-lr4}")
            String clientId) {

        return createFactory(
                connectionFactory,
                configurer,
                clientId
        );
    }

    @Bean
    public DefaultJmsListenerContainerFactory
    notificationJmsListenerContainerFactory(
            ConnectionFactory connectionFactory,
            DefaultJmsListenerContainerFactoryConfigurer configurer,
            @Value("${spring.jms.client-id:touristroute-lr4}")
            String clientId) {

        return createFactory(
                connectionFactory,
                configurer,
                clientId + "-notification"
        );
    }

    private DefaultJmsListenerContainerFactory createFactory(
            ConnectionFactory connectionFactory,
            DefaultJmsListenerContainerFactoryConfigurer configurer,
            String clientId) {

        DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();

        configurer.configure(factory, ConnectionFactoryUnwrapper.unwrapCaching(connectionFactory));

        factory.setClientId(clientId);

        factory.setPubSubDomain(true);

        factory.setSubscriptionDurable(true);

        return factory;
    }
}
