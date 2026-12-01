package cl.duoc.pedidoscoffee.pedidoscoffee360_consumer.model;

//Evento que se publica en Kafka cuando un pedido falla los 3 intentos en RabbitMQ.
//fecha va como texto ISO-8601 (ej: 2026-11-30T22:50:00Z)
public record PedidoErrorEvento(String id, String tipo, String cola,
                                String descripcion, int intentos, String fecha) {}
