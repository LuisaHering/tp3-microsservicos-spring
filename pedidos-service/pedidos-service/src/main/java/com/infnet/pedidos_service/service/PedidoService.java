package com.infnet.pedidos_service.service;

import com.infnet.pedidos_service.domain.Pedido;
import com.infnet.pedidos_service.dto.PedidoRequest;
import com.infnet.pedidos_service.dto.ProdutoDTO;
import com.infnet.pedidos_service.repository.PedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class PedidoService {

    @Autowired
    private PedidoRepository repository;

    @Autowired
    private WebClient produtosWebClient;

    public Mono<Pedido> criarPedido(PedidoRequest request) {
        // 1. Buscar produto do serviço externo via WebClient
        return produtosWebClient.get()
                .uri("/api/produtos/{id}", request.getProdutoId())
                .retrieve()
                .onStatus(status -> status.value() == 404,
                        response -> Mono.error(new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Produto não encontrado")))
                .bodyToMono(ProdutoDTO.class)
                .flatMap(produto -> {
                    // 2. Verificar estoque
                    if (produto.getEstoque() < request.getQuantidade()) {
                        return Mono.error(new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Estoque insuficiente. Disponível: " + produto.getEstoque()));
                    }

                    // 3. Criar pedido
                    Pedido pedido = new Pedido();
                    pedido.setProdutoId(produto.getId());
                    pedido.setProdutoNome(produto.getNome());
                    pedido.setQuantidade(request.getQuantidade());
                    pedido.setPrecoUnitario(produto.getPreco());
                    pedido.setValorTotal(
                            produto.getPreco()
                                    .multiply(BigDecimal.valueOf(request.getQuantidade())));
                    pedido.setStatus("PENDENTE");
                    pedido.setClienteNome(request.getClienteNome());
                    pedido.setCreatedAt(LocalDateTime.now());
                    pedido.setUpdatedAt(LocalDateTime.now());

                    // 4. Salvar no banco
                    return repository.save(pedido);
                });
    }
}