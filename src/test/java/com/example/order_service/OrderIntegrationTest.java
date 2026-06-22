package com.example.order_service;

import com.example.order_service.dto.OrderDTO;
import com.example.order_service.entity.Order;
import com.example.order_service.entity.OrderStatus;
import com.example.order_service.repository.OrderRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.config.ObjectMapperConfig;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.time.LocalDateTime;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.url=jdbc:sqlite:file:testdb?mode=memory&cache=shared&date_class=TEXT",
                "spring.datasource.driver-class-name=org.sqlite.JDBC",
                "spring.datasource.username=sa",
                "spring.datasource.password=sa",
                "spring.jpa.database-platform=org.hibernate.community.dialect.SQLiteDialect",
                "spring.jpa.properties.hibernate.dialect=org.hibernate.community.dialect.SQLiteDialect",
                "spring.liquibase.enabled=true",
                "spring.jpa.hibernate.ddl-auto=create-drop"
        }
)
public class OrderIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private OrderRepository orderRepository;

    // 1. Внедряем готовый маппер из контекста Spring Boot
    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.baseURI = "http://localhost";

        // Включаем вывод логов запроса и ответа в консоль, если тест упал
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

        // 2. Передаем Spring-маппер в настройки RestAssured
        RestAssured.config = RestAssured.config().objectMapperConfig(
                ObjectMapperConfig.objectMapperConfig().jackson2ObjectMapperFactory(
                        (type, charset) -> objectMapper
                )
        );

        orderRepository.deleteAll();
    }

    @Test
    void createOrderAndGetItBack() {
        // 1. ФОРМИРУЕМ ЗАКАЗ
        OrderDTO orderDTO = OrderDTO.builder()
                .customerId(1L)
                .status(OrderStatus.CREATED.name())
                .createdAt(LocalDateTime.now())
                .build();

        // 2. СОЗДАЕМ ЗАКАЗ (POST)
        Long createdOrderId = given()
                .contentType(ContentType.JSON)
                .body(orderDTO)
                .when()
                .post("/orders")
                .then()
                .statusCode(200)
                .body("id", notNullValue())
                .body("customerId", equalTo(1))
                .body("status", equalTo("CREATED"))
                .body("createdAt", notNullValue())
                .extract()
                .jsonPath()
                .getLong("id");

        // 3. ПРОВЕРЯЕМ БД
        List<Order> orders = orderRepository.findAll();
        assertThat(orders).hasSize(1);

        Order savedOrder = orders.get(0);
        assertThat(savedOrder.getId()).isEqualTo(createdOrderId);
        assertThat(savedOrder.getCustomerId()).isEqualTo(1L);
        assertThat(savedOrder.getStatus().name()).isEqualTo("CREATED");
        assertThat(savedOrder.getCreatedAt()).isNotNull();

        // 4. ПОЛУЧАЕМ ЗАКАЗ (GET)
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/orders/" + createdOrderId)
                .then()
                .statusCode(200)
                .body("customerId", equalTo(1))
                .body("status", equalTo("CREATED"))
                .body("createdAt", notNullValue());
    }
}