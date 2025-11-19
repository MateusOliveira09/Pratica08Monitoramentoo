package com.exemplo.pedidoservice.controller;

import com.exemplo.pedidoservice.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Random;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    @Autowired
    private PedidoService pedidoService;

    @GetMapping("/status")
    public ResponseEntity<String> status() {
        return ResponseEntity.ok("PedidoService está online e saudável.");
    }

    @PostMapping
    public ResponseEntity<String> criarPedido() {
        // Simula a criação de um pedido e registra a métrica de negócio
        Random random = new Random();
        BigDecimal valor = BigDecimal.valueOf(10 + (100 - 10) * random.nextDouble());
        pedidoService.registrarValorPedido(valor);

        // Simula um erro 500 ocasional para fins de monitoramento
        if (random.nextInt(10) == 0) { // 10% de chance de erro
            return ResponseEntity.status(500).body("Erro interno ao processar o pedido.");
        }

        return ResponseEntity.ok("Pedido criado com sucesso. Valor: " + valor);
    }
}
