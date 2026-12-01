package cl.duoc.kafka_admin.controller;

import cl.duoc.kafka_admin.dto.*;

import cl.duoc.kafka_admin.service.KafkaAdminService;

import jakarta.validation.Valid;

import java.util.Map;

import java.util.Set;

import org.springframework.http.HttpStatus;

import org.springframework.web.bind.annotation.*;

@RestController

@RequestMapping("/api/kafka/topics")

public class KafkaAdminController {

  private final KafkaAdminService service;

  public KafkaAdminController(

    KafkaAdminService service) {

    this.service = service;

  }

  @GetMapping

  public Set < String > listar() {

    return service.listarTopics();

  }

  @GetMapping("/{nombre}")

  public Map < String, Object > consultar(

    @PathVariable String nombre) {

    return service.consultarTopic(nombre);

  }

  @PostMapping

  @ResponseStatus(HttpStatus.CREATED)

  public Map < String, Object > crear(

    @Valid @RequestBody CrearTopicRequest request) {

    return service.crearTopic(request);

  }

  @PatchMapping("/{nombre}/retention")

  @ResponseStatus(HttpStatus.NO_CONTENT)

  public void actualizarRetencion(

    @PathVariable String nombre,

    @Valid @RequestBody RetencionRequest request) {

    service.actualizarRetencion(

      nombre,

      request.retentionMs()

    );

  }

  @PatchMapping("/{nombre}/partitions")

  @ResponseStatus(HttpStatus.NO_CONTENT)

  public void aumentarParticiones(

    @PathVariable String nombre,

    @Valid @RequestBody ParticionesRequest request) {

    service.aumentarParticiones(

      nombre,

      request.total()

    );

  }

  @DeleteMapping("/{nombre}")

  @ResponseStatus(HttpStatus.NO_CONTENT)

  public void eliminar(@PathVariable String nombre) {

    service.eliminarTopic(nombre);

  }

}