package com.infnet.produtos_service.controller;

import com.infnet.produtos_service.domain.Produto;
import com.infnet.produtos_service.repository.ProdutoRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {

    @Autowired
    private ProdutoRepository repository;

    // GET /api/produtos - Lista todos
    @GetMapping
    public Flux<Produto> listarTodos() {
        return repository.findAll();
    }

    // GET /api/produtos/{id} - Busca por ID
    @GetMapping("/{id}")
    public Mono<ResponseEntity<Produto>> buscarPorId(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    // GET /api/produtos/buscar?nome=x - Busca por nome
    @GetMapping("/buscar")
    public Flux<Produto> buscarPorNome(@RequestParam String nome) {
        return repository.findByNomeContainingIgnoreCase(nome);
    }

    // POST /api/produtos - Cria produto
    @PostMapping
    public Mono<ResponseEntity<Produto>> criar(@Valid @RequestBody Produto produto) {
        produto.setCreatedAt(LocalDateTime.now());
        produto.setUpdatedAt(LocalDateTime.now());

        return repository.save(produto)
                .map(saved -> ResponseEntity.status(HttpStatus.CREATED).body(saved));
    }

    // PUT /api/produtos/{id} - Atualiza produto
    @PutMapping("/{id}")
    public Mono<ResponseEntity<Produto>> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody Produto produto) {

        return repository.findById(id)
                .flatMap(existente -> {
                    existente.setNome(produto.getNome());
                    existente.setDescricao(produto.getDescricao());
                    existente.setPreco(produto.getPreco());
                    existente.setEstoque(produto.getEstoque());
                    existente.setUpdatedAt(LocalDateTime.now());
                    return repository.save(existente);
                })
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    // DELETE /api/produtos/{id} - Deleta produto
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deletar(@PathVariable Long id) {
        return repository.findById(id)
                .flatMap(produto -> repository.delete(produto)
                        .then(Mono.just(ResponseEntity.noContent().<Void>build())))
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }
}