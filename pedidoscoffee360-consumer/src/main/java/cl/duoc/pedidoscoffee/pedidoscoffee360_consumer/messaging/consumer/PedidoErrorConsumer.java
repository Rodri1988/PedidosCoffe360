package cl.duoc.pedidoscoffee.pedidoscoffee360_consumer.messaging.consumer;

import cl.duoc.pedidoscoffee.pedidoscoffee360_consumer.model.PedidoErrorEvento;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PedidoErrorConsumer {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(
        topics = "${app.kafka.topic.errores}",
        groupId = "grupo-pedidos-errores"
    )
    public void consumir(String mensaje) throws Exception {

        System.out.println("[KAFKA] Mensaje recibido: " + mensaje);

        PedidoErrorEvento evento = objectMapper.readValue(mensaje, PedidoErrorEvento.class);

        if (evento.id() == null || evento.id().isBlank() ||
            evento.tipo() == null || evento.tipo().isBlank() ||
            evento.cola() == null || evento.cola().isBlank()) {

            throw new IllegalArgumentException("Evento invalido: faltan datos obligatorios");
        }

        System.out.println("[KAFKA] Error de pedido registrado: pedido " + evento.id()
                + " (" + evento.tipo() + ") en la cola " + evento.cola()
                + " tras " + evento.intentos() + " intentos");
    }
}
