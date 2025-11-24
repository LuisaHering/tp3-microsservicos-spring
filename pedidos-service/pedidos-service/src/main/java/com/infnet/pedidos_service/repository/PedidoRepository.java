package com.infnet.pedidos_service.repository;

import com.infnet.pedidos_service.domain.Pedido;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface PedidoRepository extends ReactiveCrudRepository<Pedido, Long> {

    Flux<Pedido> findByProdutoId(Long produtoId);

    Flux<Pedido> findByStatus(String status);

    Flux<Pedido> findByClienteNomeContainingIgnoreCase(String clienteNome);
}