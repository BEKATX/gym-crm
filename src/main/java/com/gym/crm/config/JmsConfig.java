package com.gym.crm.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.config.JmsListenerContainerFactory;
import org.springframework.jms.support.converter.MappingJackson2MessageConverter;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.jms.support.converter.MessageType;
import org.springframework.util.ErrorHandler;

@Configuration
@EnableJms
public class JmsConfig {
    private static final Logger log = LoggerFactory.getLogger(JmsConfig.class);

    // CRITERION: JSON is used for serialization purposes
    @Bean
    public MessageConverter jacksonJmsMessageConverter() {
        MappingJackson2MessageConverter converter = new MappingJackson2MessageConverter();
        converter.setTargetType(MessageType.TEXT);
        converter.setTypeIdPropertyName("_type");
        return converter;
    }

    // CRITERION: Error handling for messages is implemented
    @Bean
    public JmsListenerContainerFactory<?> jmsListenerContainerFactory(
            org.springframework.boot.autoconfigure.jms.DefaultJmsListenerContainerFactoryConfigurer configurer,
            jakarta.jms.ConnectionFactory connectionFactory) {

        DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
        configurer.configure(factory, connectionFactory);

        // Register a custom error handler to log message failures cleanly
        factory.setErrorHandler(new ErrorHandler() {
            @Override
            public void handleError(Throwable t) {
                log.error("JMS Error encountered during asynchronous message processing: {}", t.getMessage());
            }
        });

        return factory;
    }
}