package cl.duoc.pedidoscoffee.pedidoscoffee360_consumer.config.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic pedidosErroresTopic(@Value("${app.kafka.topic.errores}") String name) {
        return TopicBuilder.name(name).partitions(3).replicas(1)
                .config("retention.ms", "604800000")
                .config("cleanup.policy", "delete").build();
    }

    @Bean
    public NewTopic pedidosErroresAuditoriaTopic(@Value("${app.kafka.topic.auditoria}") String name) {
        return TopicBuilder.name(name).partitions(2).replicas(1)
                .config("retention.ms", "2592000000")
                .config("cleanup.policy", "delete").build();
    }

    //Mismo codigo opcional del profe. Tiene 3 particiones (igual que pedidos-errores)
    //porque el DLT publica en la misma particion del mensaje original.
    @Bean
    public NewTopic pedidosErroresDltTopic(@Value("${app.kafka.topic.dlt}") String name) {
        return TopicBuilder.name(name).partitions(3).replicas(1).build();
    }
}
