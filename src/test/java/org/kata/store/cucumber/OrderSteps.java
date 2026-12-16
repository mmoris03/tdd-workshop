package org.kata.store.cucumber;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.function.Executable;
import org.kata.store.domain.OrderStatus;
import org.kata.store.repository.InMemoryOrderRepository;
import org.kata.store.repository.InMemoryUserRepository;
import org.kata.store.repository.OrderRepository;
import org.kata.store.repository.UserRepository;
import org.kata.store.service.OrderService;
import org.kata.store.service.UserService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Steps de orders.feature: traducen cada frase a llamadas a los servicios reales con repositorios en memoria.
 * Cucumber crea una instancia nueva por escenario, así que cada escenario empieza con la tienda vacía.
 */
public class OrderSteps {

    private static final BigDecimal DEFAULT_PRICE = new BigDecimal("50.00");

    private final OrderRepository orderRepository = new InMemoryOrderRepository();
    private final UserRepository userRepository = new InMemoryUserRepository();
    private final UserService userService = new UserService(userRepository);
    private final OrderService orderService = new OrderService(userRepository, orderRepository);

    private RuntimeException rejection;

    @Given("un usuario con id {long} llamado {string} {string}")
    public void unUsuarioRegistrado(long userId, String name, String surname) {
        userService.register(userId, name, surname);
    }

    @Given("el pedido {long} del usuario {long} en estado {string}")
    public void unPedidoEnEstado(long orderId, long userId, String status) {
        orderService.createOrder(orderId, userId, DEFAULT_PRICE);
        OrderStatus target = OrderStatus.valueOf(status);
        while (statusOf(orderId) != target) {
            orderService.advanceOrder(orderId);
        }
    }

    @When("el usuario {long} crea el pedido {long} de {bigdecimal} euros")
    public void elUsuarioCreaUnPedido(long userId, long orderId, BigDecimal price) {
        orderService.createOrder(orderId, userId, price);
    }

    @When("avanzo el pedido {long}")
    public void avanzoElPedido(long orderId) {
        orderService.advanceOrder(orderId);
    }

    @When("intento cambiar el pedido {long} al estado {string}")
    public void intentoCambiarElEstado(long orderId, String status) {
        attempt(() -> orderService.changeOrderStatus(orderId, OrderStatus.valueOf(status)));
    }

    @When("intento avanzar el pedido {long}")
    public void intentoAvanzarElPedido(long orderId) {
        attempt(() -> orderService.advanceOrder(orderId));
    }

    @When("intento crear el pedido {long} de {bigdecimal} euros para el usuario {long}")
    public void intentoCrearUnPedido(long orderId, BigDecimal price, long userId) {
        attempt(() -> orderService.createOrder(orderId, userId, price));
    }

    @Then("el pedido {long} está en estado {string}")
    public void elPedidoEstaEnEstado(long orderId, String status) {
        assertEquals(OrderStatus.valueOf(status), statusOf(orderId));
    }

    @Then("se rechaza con el mensaje {string}")
    public void seRechazaConElMensaje(String message) {
        assertEquals(message, rejection.getMessage());
    }

    private void attempt(Executable action) {
        rejection = assertThrows(RuntimeException.class, action);
    }

    private OrderStatus statusOf(long orderId) {
        return orderRepository.findById(orderId).orElseThrow().status();
    }
}
