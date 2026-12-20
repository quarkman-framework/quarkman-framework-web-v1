package com.miempresa.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.miempresa.contract.model.ClienteResponse;
import com.miempresa.dto.ClienteDto;
import com.miempresa.mapper.ClienteMapper;
import com.miempresa.service.ClienteService;
import dev.quarkman.web.util.QuarkManWebEtag;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.UriInfo;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

/**
 * <b>Class</b>: ClienteEtagSourceTest<br/>
 * <b>Description</b>: Prueba unitaria de la fuente de ETag para If-Match.<br/>
 * <b>Copyright</b>: &copy; 2026 Luis Gustavo Cueva Basso. Licencia Apache 2.0 --
 *     ver LICENSE.txt en la raiz del proyecto.<br/>
 * <b>Company</b>: QuarkMan Platform<br/>
 */
class ClienteEtagSourceTest {

  private static final String ID = UUID.randomUUID().toString();

  private final ObjectMapper objectMapper = new ObjectMapper();
  private final ClienteMapper mapper = Mappers.getMapper(ClienteMapper.class);
  private ClienteService service;
  private ClienteEtagSource source;
  private MultivaluedMap<String, String> pathParams;
  private ContainerRequestContext request;

  @BeforeEach
  void setUp() {
    service = mock(ClienteService.class);
    source = new ClienteEtagSource(service, mapper, objectMapper);
    pathParams = new MultivaluedHashMap<>();
    UriInfo uriInfo = mock(UriInfo.class);
    when(uriInfo.getPathParameters()).thenReturn(pathParams);
    request = mock(ContainerRequestContext.class);
    when(request.getUriInfo()).thenReturn(uriInfo);
  }

  @Test
  @DisplayName("devuelve el mismo ETag que Web API calcula en el GET")
  void etagDelCliente() throws Exception {
    ClienteDto dto = ClienteDto.builder().id(ID).nombres("Ana").apellidos("Torres")
        .tipoDocumento("DNI").numeroDocumento("ABC123").build();
    when(service.obtener(ID)).thenReturn(Optional.of(dto));
    pathParams.putSingle(ClienteEtagSource.CLIENTE_ID, ID);
    ClienteResponse response = mapper.toResponse(dto);

    String esperado = QuarkManWebEtag.generate(objectMapper.writeValueAsString(response));

    assertEquals(esperado, source.currentEtag(request));
  }

  @Test
  @DisplayName("devuelve null si el cliente no existe")
  void clienteInexistente() {
    when(service.obtener(ID)).thenReturn(Optional.empty());
    pathParams.putSingle(ClienteEtagSource.CLIENTE_ID, ID);

    assertNull(source.currentEtag(request));
  }

  @Test
  @DisplayName("devuelve null si la ruta no tiene clienteId")
  void sinClienteId() {
    assertNull(source.currentEtag(request));
  }
}
