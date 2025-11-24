package com.infnet.pedidos_service.domain;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("pedidos")
public class Pedido {

    @Id
    private Long id;

    @NotNull(message = "Produto ID é obrigatório")
    private Long produtoId;

    @NotBlank(message = "Nome do produto é obrigatório")
    private String produtoNome;

    @NotNull(message = "Quantidade é obrigatória")
    @Min(value = 1, message = "Quantidade mínima é 1")
    private Integer quantidade;

    @NotNull(message = "Preço unitário é obrigatório")
    private BigDecimal precoUnitario;

    @NotNull(message = "Valor total é obrigatório")
    private BigDecimal valorTotal;

    private String status = "PENDENTE";

    private String clienteNome;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}