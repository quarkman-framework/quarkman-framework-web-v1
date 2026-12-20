package com.miempresa.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.miempresa.mapper.ClienteMapper;
import com.miempresa.service.ClienteService;
import dev.quarkman.web.etag.QuarkManWebEtagSource;
import dev.quarkman.web.util.QuarkManWebEtag;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import java.io.UncheckedIOException;

/**
 * <b>Class</b>: ClienteEtagSource<br/>
 * <b>Description</b>: Da a Web API el ETag actual de un cliente, para evaluar {@code If-Match}
 *     en PUT y DELETE (control de actualizaciones perdidas). Calcula el ETag igual que Web API
 *     en el GET: el hash del JSON de {@code ClienteResponse}.<br/>
 * <b>Copyright</b>: &copy; 2026 Luis Gustavo Cueva Basso. Licencia Apache 2.0 --
 *     ver LICENSE.txt en la raiz del proyecto.<br/>
 * <b>Company</b>: QuarkMan Platform<br/>
 */
@ApplicationScoped
@SuppressWarnings("PMD.LawOfDemeter") // lee la ruta del contexto que le da Web API
public class ClienteEtagSource implements QuarkManWebEtagSource {

  static final String CLIENTE_ID = "clienteId";

  private final ClienteService service;
  private final ClienteMapper mapper;
  private final ObjectMapper objectMapper;

  /**
   * Crea la fuente de ETag.
   *
   * @param service logica de negocio
   * @param mapper conversion entre dto y contrato
   * @param objectMapper el mismo ObjectMapper que usa Web API
   */
  @Inject
  public ClienteEtagSource(ClienteService service, ClienteMapper mapper,
      ObjectMapper objectMapper) {
    this.service = service;
    this.mapper = mapper;
    this.objectMapper = objectMapper;
  }

  @Override
  public String currentEtag(ContainerRequestContext requestContext) {
    String id = requestContext.getUriInfo().getPathParameters().getFirst(CLIENTE_ID);
    if (id == null) {
      return null;
    }
    return service.obtener(id).map(mapper::toResponse).map(this::etag).orElse(null);
  }

  private String etag(Object representacion) {
    try {
      return QuarkManWebEtag.generate(objectMapper.writeValueAsString(representacion));
    } catch (JsonProcessingException e) {
      throw new UncheckedIOException(e);
    }
  }
}
