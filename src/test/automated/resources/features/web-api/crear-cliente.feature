@ignore
Feature: Crea un cliente (lo usan otros features)

  Scenario:
    Given url karate.properties['url.base']
    * def base = read('classpath:features/comunes/cliente.json')
    And path 'clientes'
    And request karate.merge(base, { ocupacion: 'Cliente ' + n })
    When method post
    Then status 201
