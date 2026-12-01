package cl.duoc.pedidoscoffee.pedidoscoffee360_consumer.service;

import cl.duoc.pedidoscoffee.pedidoscoffee360_consumer.messaging.producer.PedidoErrorProducer;
import cl.duoc.pedidoscoffee.pedidoscoffee360_consumer.model.PedidoErrorEvento;
import java.time.Instant;
import org.springframework.stereotype.Service;

@Service
public class PedidoErrorService {

    private final PedidoErrorProducer producer;

    public PedidoErrorService(PedidoErrorProducer producer) {
        this.producer = producer;
    }

    //El mensaje de RabbitMQ tiene el formato: id|tipo|ubicacion|descripcion|decaf|estado
    //Si Kafka falla, solo se deja un log: el NACK a la DLQ de RabbitMQ no se ve afectado.
    public void registrar(String mensaje, String cola, int intentos) {
        try {
            String[] partes = mensaje.split("\\|", -1);
            String id = partes.length > 0 ? partes[0] : "desconocido";
            String tipo = (partes.length > 1 && !partes[1].isBlank()) ? partes[1] : "desconocido";
            String descripcion = partes.length > 3 ? partes[3] : mensaje;
            var evento = new PedidoErrorEvento(id, tipo, cola, descripcion, intentos, Instant.now().toString());
            producer.publicar(evento).exceptionally(ex -> {
                System.out.println("[KAFKA] No se pudo publicar el error del pedido " + id + ": " + ex.getMessage());
                return null;
            });
        } catch (RuntimeException ex) {
            System.out.println("[KAFKA] No se pudo registrar el error del pedido: " + ex.getMessage());
        }
    }
}
