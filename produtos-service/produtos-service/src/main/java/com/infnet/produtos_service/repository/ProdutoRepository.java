package com.infnet.produtos_service.repository;

import com.infnet.produtos_service.domain.Produto;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@Repository
public interface ProdutoRepository extends ReactiveCrudRepository<Produto, Long> {

    Flux<Produto> findByNomeContainingIgnoreCase(String nome);

    Flux<Produto> findByPrecoLessThanEqual(BigDecimal preco);
}