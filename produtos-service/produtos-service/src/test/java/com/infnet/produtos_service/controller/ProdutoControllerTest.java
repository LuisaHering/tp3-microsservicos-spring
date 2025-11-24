package com.infnet.produtos_service.controller;

import com.infnet.produtos_service.domain.Produto;
import com.infnet.produtos_service.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@Testcontainers
class ProdutoControllerTest {

    // Container PostgreSQL para testes
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("test")
            .withUsername("test")
            .withPassword("test");

    // Configurar conexão dinamicamente
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        // R2DBC
        registry.add("spring.r2dbc.url",
                () -> String.format("r2dbc:postgresql://%s:%d/%s",
                        postgres.getHost(),
                        postgres.getFirstMappedPort(),
                        postgres.getDatabaseName()));
        registry.add("spring.r2dbc.username", postgres::getUsername);
        registry.add("spring.r2dbc.password", postgres::getPassword);

        // Flyway
        registry.add("spring.flyway.url", postgres::getJdbcUrl);
        registry.add("spring.flyway.user", postgres::getUsername);
        registry.add("spring.flyway.password", postgres::getPassword);
    }

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private ProdutoRepository repository;

    @BeforeEach
    void setUp() {
        // Limpar banco antes de cada teste
        repository.deleteAll().block();
    }

    @Test
    void deveCriarProduto() {
        // Arrange (preparar)
        Produto produto = new Produto();
        produto.setNome("Mouse Gamer");
        produto.setDescricao("Mouse RGB");
        produto.setPreco(new BigDecimal("150.00"));
        produto.setEstoque(20);

        // Act & Assert (executar e verificar)
        webTestClient.post()
                .uri("/api/produtos")
                .bodyValue(produto)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(Produto.class)
                .value(p -> {
                    assertThat(p.getId()).isNotNull();
                    assertThat(p.getNome()).isEqualTo("Mouse Gamer");
                });
    }

    @Test
    void deveListarTodosProdutos() {
        // Arrange - Criar 2 produtos
        Produto p1 = new Produto();
        p1.setNome("Teclado");
        p1.setPreco(new BigDecimal("200.00"));
        p1.setEstoque(15);

        Produto p2 = new Produto();
        p2.setNome("Headset");
        p2.setPreco(new BigDecimal("300.00"));
        p2.setEstoque(10);

        repository.save(p1).block();
        repository.save(p2).block();

        // Act & Assert
        webTestClient.get()
                .uri("/api/produtos")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(Produto.class)
                .hasSize(2);
    }

    @Test
    void deveBuscarProdutoPorId() {
        // Arrange
        Produto produto = new Produto();
        produto.setNome("Monitor");
        produto.setPreco(new BigDecimal("800.00"));
        produto.setEstoque(5);

        Produto salvo = repository.save(produto).block();

        // Act & Assert
        webTestClient.get()
                .uri("/api/produtos/{id}", salvo.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody(Produto.class)
                .value(p -> assertThat(p.getNome()).isEqualTo("Monitor"));
    }

    @Test
    void deveRetornar404QuandoProdutoNaoExiste() {
        webTestClient.get()
                .uri("/api/produtos/999")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void deveAtualizarProduto() {
        // Arrange
        Produto produto = new Produto();
        produto.setNome("SSD 256GB");
        produto.setPreco(new BigDecimal("300.00"));
        produto.setEstoque(30);

        Produto salvo = repository.save(produto).block();

        Produto atualizado = new Produto();
        atualizado.setNome("SSD 512GB");
        atualizado.setPreco(new BigDecimal("500.00"));
        atualizado.setEstoque(25);

        // Act & Assert
        webTestClient.put()
                .uri("/api/produtos/{id}", salvo.getId())
                .bodyValue(atualizado)
                .exchange()
                .expectStatus().isOk()
                .expectBody(Produto.class)
                .value(p -> {
                    assertThat(p.getNome()).isEqualTo("SSD 512GB");
                    assertThat(p.getPreco()).isEqualByComparingTo("500.00");
                });
    }

    @Test
    void deveDeletarProduto() {
        // Arrange
        Produto produto = new Produto();
        produto.setNome("Webcam");
        produto.setPreco(new BigDecimal("250.00"));
        produto.setEstoque(12);

        Produto salvo = repository.save(produto).block();

        // Act & Assert - Deletar
        webTestClient.delete()
                .uri("/api/produtos/{id}", salvo.getId())
                .exchange()
                .expectStatus().isNoContent();

        // Verificar que foi deletado
        webTestClient.get()
                .uri("/api/produtos/{id}", salvo.getId())
                .exchange()
                .expectStatus().isNotFound();
    }
}