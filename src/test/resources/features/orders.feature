Feature: Registro de pedidos de la tienda

  Background:
    Given un usuario con id 1 llamado "Ana" "García Sánchez"

  Scenario: Un pedido nuevo empieza en borrador
    When el usuario 1 crea el pedido 10 de 50.00 euros
    Then el pedido 10 está en estado "DRAFT"

  Scenario Outline: El pedido avanza al estado siguiente
    Given el pedido 10 del usuario 1 en estado "<actual>"
    When avanzo el pedido 10
    Then el pedido 10 está en estado "<siguiente>"

    Examples:
      | actual     | siguiente  |
      | DRAFT      | PROCESSED  |
      | PROCESSED  | DISPATCHED |
      | DISPATCHED | DELIVERED  |

  Scenario: No se puede saltar un estado
    Given el pedido 10 del usuario 1 en estado "DRAFT"
    When intento cambiar el pedido 10 al estado "DISPATCHED"
    Then se rechaza con el mensaje "Cannot change order status from DRAFT to DISPATCHED"
    And el pedido 10 está en estado "DRAFT"

  Scenario: Un pedido entregado no puede cambiar de estado
    Given el pedido 10 del usuario 1 en estado "DELIVERED"
    When intento avanzar el pedido 10
    Then se rechaza con el mensaje "DELIVERED is the final status and cannot be changed"

  Scenario: No se puede crear un pedido para un usuario que no existe
    When intento crear el pedido 20 de 10.00 euros para el usuario 99
    Then se rechaza con el mensaje "User with id 99 does not exist"

  Scenario Outline: El precio del pedido tiene que ser mayor que 0
    When intento crear el pedido 20 de <precio> euros para el usuario 1
    Then se rechaza con el mensaje "Order price must be greater than 0"

    Examples:
      | precio |
      | 0      |
      | -5.50  |
