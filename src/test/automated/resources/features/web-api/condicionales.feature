@web-api @condicionales
Feature: Web API - peticiones condicionales (ETag, If-None-Match, If-Match)

  Background:
    Given url karate.properties['url.base']
    * def base = read('classpath:features/comunes/cliente.json')
    And path 'clientes'
    And request karate.merge(base, { nombres: 'Ana', apellidos: 'Torres' })
    When method post
    Then status 201
    * def id = response.id
    Given path 'clientes', id
    When method get
    Then status 200
    * def etag = responseHeaders['ETag'][0]

  Scenario: RFC 9110 §8.8.3 - El GET trae un ETag fuerte
    * match etag == '#regex "[^"]+"'

  Scenario: RFC 9110 §13.1.2 y §15.4.5 - If-None-Match con el mismo ETag responde 304 sin cuerpo
    Given path 'clientes', id
    And header If-None-Match = etag
    When method get
    Then status 304
    And match responseHeaders['ETag'][0] == etag
    And match response == ''

  Scenario: RFC 9110 §8.8.3 - Si el recurso cambia, el ETag cambia y el GET vuelve a dar 200
    Given path 'clientes', id
    And request karate.merge(base, { nombres: 'Eva', apellidos: 'Torres' })
    When method put
    Then status 200
    Given path 'clientes', id
    And header If-None-Match = etag
    When method get
    Then status 200
    And match responseHeaders['ETag'][0] != etag

  Scenario: RFC 9110 §13.1.1 - PUT con If-Match correcto actualiza
    Given path 'clientes', id
    And header If-Match = etag
    And request karate.merge(base, { nombres: 'Eva', apellidos: 'Torres' })
    When method put
    Then status 200
    And match response.nombres == 'Eva'

  Scenario: RFC 9110 §13.1.1 - PUT con If-Match viejo responde 412 y no actualiza
    Given path 'clientes', id
    And header If-Match = '"etag-viejo"'
    And request karate.merge(base, { nombres: 'Eva', apellidos: 'Torres' })
    When method put
    Then status 412
    Given path 'clientes', id
    When method get
    Then status 200
    And match response.nombres == 'Ana'

  Scenario: RFC 9110 §13.1.1 - DELETE con If-Match viejo responde 412
    Given path 'clientes', id
    And header If-Match = '"etag-viejo"'
    When method delete
    Then status 412

  Scenario: QuarkMan - @QuarkManWebNoEtag excluye una operacion
    Given path 'clientes', 'estadisticas'
    When method get
    Then status 200
    And match response.total == '#number'
    And match responseHeaders['ETag'] == '#notpresent'

  Scenario: RFC 9110 §9.3.2 - HEAD trae el mismo ETag que el GET
    Given path 'clientes', id
    When method head
    Then status 200
    And match responseHeaders['ETag'][0] == etag

  Scenario: RFC 9110 §13.1.2 - HEAD con If-None-Match igual responde 304
    Given path 'clientes', id
    And header If-None-Match = etag
    When method head
    Then status 304

  Scenario: RFC 9110 §13.1.1 - If-Match * con un recurso que existe actualiza
    Given path 'clientes', id
    And header If-Match = '*'
    And request karate.merge(base, { nombres: 'Eva', apellidos: 'Torres' })
    When method put
    Then status 200

  Scenario: RFC 9110 §13.1.1 - If-Match * con un recurso que no existe responde 412
    Given path 'clientes', '3fa85f64-5717-4562-b3fc-2c963f66afa6'
    And header If-Match = '*'
    And request karate.merge(base, { nombres: 'Eva', apellidos: 'Torres' })
    When method put
    Then status 412

  Scenario: RFC 9110 §8.8.3.2 - If-Match usa comparacion fuerte: un ETag debil (W/) responde 412
    Given path 'clientes', id
    And header If-Match = 'W/' + etag
    And request karate.merge(base, { nombres: 'Eva', apellidos: 'Torres' })
    When method put
    Then status 412

  Scenario: RFC 9457 §3 - El 412 de un GET trae Problem Details (application/problem+json)
    Given path 'clientes', id
    And header If-Match = '"etag-viejo"'
    When method get
    Then status 412
    And match responseHeaders['Content-Type'][0] contains 'application/problem+json'
    And match response contains { type: '#string', title: 'Precondition Failed', status: 412 }
