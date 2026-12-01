package cl.duoc.kafka_admin.service;

import cl.duoc.kafka_admin.dto.CrearTopicRequest;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.apache.kafka.clients.admin.*;
import org.apache.kafka.common.KafkaFuture;
import org.apache.kafka.common.Node;
import org.apache.kafka.common.config.ConfigResource;
import org.apache.kafka.common.errors.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
@Service
public class KafkaAdminService {
  private final AdminClient admin;
  public KafkaAdminService(AdminClient admin) {
    this.admin = admin;
  }
  public Set < String > listarTopics() {
    return esperar(
      admin.listTopics().names()
    );
  }
  public Map < String, Object > crearTopic(
    CrearTopicRequest request) {
    validarTopicLaboratorio(request.nombre());
    int brokers = esperar(
      admin.describeCluster().nodes()
    ).size();
    if (request.replicas() > brokers) {
      throw new ResponseStatusException(
        HttpStatus.BAD_REQUEST,
        "No hay suficientes brokers para esas replicas"
      );
    }
    NewTopic topic = new NewTopic(
      request.nombre(),
      request.particiones(),
      request.replicas().shortValue()
    );
    topic.configs(Map.of(
      "retention.ms",
      request.retentionMs().toString(),
      "cleanup.policy",
      request.cleanupPolicy()
    ));
    esperar(
      admin.createTopics(List.of(topic)).all()
    );
    return Map.of(
      "mensaje", "Topic creado",
      "nombre", request.nombre()
    );
  }
  public Map < String, Object > consultarTopic(String nombre) {
    TopicDescription descripcion = esperar(
      admin.describeTopics(List.of(nombre))
      .topicNameValues()
      .get(nombre)
    );
    ConfigResource recurso = new ConfigResource(
      ConfigResource.Type.TOPIC,
      nombre
    );
    Config configuracion = esperar(
      admin.describeConfigs(List.of(recurso))
      .values()
      .get(recurso)
    );
    return Map.of(
      "nombre", nombre,
      "particiones",
      descripcion.partitions().size(),
      "replicationFactor",
      descripcion.partitions().get(0)

      .replicas().size(),

      "retentionMs",

      configuracion.get("retention.ms").value(),

      "retentionBytes",

      configuracion.get("retention.bytes").value(),

      "cleanupPolicy",

      configuracion.get("cleanup.policy").value(),

      "detalleParticiones",

      descripcion.partitions().stream()

      .map(p -> Map.of(

        "particion", p.partition(),

        "leader",

        p.leader() == null ? -1 : p.leader().id(),

        "replicas",

        p.replicas().stream()

        .map(Node::id).toList(),

        "isr",

        p.isr().stream()

        .map(Node::id).toList()

      )).toList()

    );

  }

  public void actualizarRetencion(

    String nombre, long retentionMs) {

    validarTopicLaboratorio(nombre);

    ConfigResource recurso = new ConfigResource(

      ConfigResource.Type.TOPIC,

      nombre

    );

    AlterConfigOp operacion = new AlterConfigOp(

      new ConfigEntry(

        "retention.ms",

        String.valueOf(retentionMs)

      ),

      AlterConfigOp.OpType.SET

    );

    esperar(

      admin.incrementalAlterConfigs(

        Map.of(recurso, List.of(operacion))

      ).all()

    );

  }

  public void aumentarParticiones(

    String nombre, int total) {

    validarTopicLaboratorio(nombre);

    TopicDescription descripcion = esperar(

      admin.describeTopics(List.of(nombre))

      .topicNameValues()

      .get(nombre)

    );

    int actuales = descripcion.partitions().size();

    if (total <= actuales) {

      throw new ResponseStatusException(

        HttpStatus.BAD_REQUEST,

        "El nuevo total debe ser mayor a " + actuales

      );

    }

    esperar(

      admin.createPartitions(

        Map.of(nombre, NewPartitions.increaseTo(total))

      ).all()

    );

  }

  public void eliminarTopic(String nombre) {

    validarTopicLaboratorio(nombre);

    esperar(

      admin.deleteTopics(List.of(nombre)).all()

    );

  }

  private void validarTopicLaboratorio(String nombre) {

    if (!nombre.startsWith("lab-")) {

      throw new ResponseStatusException(

        HttpStatus.BAD_REQUEST,

        "Solo se pueden modificar topics lab-"

      );

    }

  }

  private < T > T esperar(KafkaFuture < T > futuro) {

    try {

      return futuro.get(12, TimeUnit.SECONDS);

    } catch (InterruptedException e) {

      Thread.currentThread().interrupt();

      throw new ResponseStatusException(

        HttpStatus.SERVICE_UNAVAILABLE,

        "Operacion interrumpida"

      );

    } catch (TimeoutException e) {

      throw new ResponseStatusException(

        HttpStatus.GATEWAY_TIMEOUT,

        "Kafka no respondio a tiempo"

      );

    } catch (ExecutionException e) {

      Throwable causa = e.getCause();

      if (causa instanceof TopicExistsException) {

        throw new ResponseStatusException(

          HttpStatus.CONFLICT,

          "El topic ya existe"

        );

      }

      if (causa instanceof UnknownTopicOrPartitionException) {

        throw new ResponseStatusException(

          HttpStatus.NOT_FOUND,

          "Topic no encontrado"

        );

      }

      if (causa instanceof InvalidReplicationFactorException

        ||
        causa instanceof InvalidPartitionsException

        ||
        causa instanceof InvalidConfigurationException

        ||
        causa instanceof InvalidTopicException) {

        throw new ResponseStatusException(

          HttpStatus.BAD_REQUEST,

          causa.getMessage()

        );

      }

      if (causa instanceof

        org.apache.kafka.common.errors.TimeoutException) {

        throw new ResponseStatusException(

          HttpStatus.GATEWAY_TIMEOUT,

          "Kafka no respondio a tiempo"

        );

      }

      throw new ResponseStatusException(

        HttpStatus.SERVICE_UNAVAILABLE,

        "No se pudo completar la operacion en Kafka"

      );

    }

  }

}