package com.infnet.pedidos_service.controller;

import com.infnet.pedidos_service.domain.Pedido;
import com.infnet.pedidos_service.dto.PedidoRequest;
import com.infnet.pedidos_service.repository.PedidoRepository;
import com.infnet.pedidos_service.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    @Autowired
    private PedidoService service;

    @Autowired
    private PedidoRepository repository;

    @GetMapping
    public Flux<Pedido> listarTodos() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<Pedido>> buscarPorId(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Mono<ResponseEntity<Pedido>> criar(@Valid @RequestBody PedidoRequest request) {
        return service.criarPedido(request)
                .map(pedido -> ResponseEntity
                        .status(HttpStatus.CREATED)
                        .body(pedido));
    }

    @GetMapping("/produto/{produtoId}")
    public Flux<Pedido> buscarPorProduto(@PathVariable Long produtoId) {
        return repository.findByProdutoId(produtoId);
    }

    @GetMapping("/status/{status}")
    public Flux<Pedido> buscarPorStatus(@PathVariable String status) {
        return repository.findByStatus(status);
    }
}