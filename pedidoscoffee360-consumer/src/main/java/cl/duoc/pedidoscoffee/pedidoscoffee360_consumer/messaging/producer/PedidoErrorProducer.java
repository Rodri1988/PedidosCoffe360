package cl.duoc.pedidoscoffee.pedidoscoffee360_consumer.messaging.producer;

import cl.duoc.pedidoscoffee.pedidoscoffee360_consumer.model.PedidoErrorEvento;
import java.util.concurrent.CompletableFuture;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class PedidoErrorProducer {

    private final KafkaTemplate<String, PedidoErrorEvento> kafkaTemplate;
    private final String topic;

    public PedidoErrorProducer(KafkaTemplate<String, PedidoErrorEvento> kafkaTemplate,
                               @Value("${app.kafka.topic.errores}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public CompletableFuture<Void> publicar(PedidoErrorEvento evento) {
        //La clave es el tipo de cafe: los errores del mismo tipo van a la misma particion
        String key = evento.tipo().trim().toLowerCase(java.util.Locale.ROOT);
        return kafkaTemplate.send(topic, key, evento).thenAccept(resultado -> {
            var metadata = resultado.getRecordMetadata();
            System.out.printf("[KAFKA] Error del pedido %s publicado: particion=%d, offset=%d%n",
                    evento.id(), metadata.partition(), metadata.offset());
        });
    }
}
