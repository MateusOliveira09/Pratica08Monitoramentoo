package com.exemplo.pedidoservice.service;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class PedidoService {

    @Autowired
    private MeterRegistry registry;

    /**
     * Demonstração de métrica personalizada com Micrometer.
     * Registra o valor de cada pedido criado.
     * @param valor O valor do pedido.
     */
    public void registrarValorPedido(BigDecimal valor) {
        // registry.summary("pedidos.valor") cria um Summary que registra a distribuição de valores.
        registry.summary("pedidos.valor", "unidade", "BRL")
                .record(valor.doubleValue());
        System.out.println("Métrica registrada: pedidos.valor = " + valor);
    }

    // Outros métodos da API...
}
