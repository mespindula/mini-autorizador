package br.com.vr.application.controller;

import br.com.vr.application.dto.request.TransacaoRequest;
import br.com.vr.domain.service.CartaoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transacoes")
public class TransacaoController implements TransacaoApi {

    private final CartaoService cartaoService;

    public TransacaoController(CartaoService cartaoService) {
        this.cartaoService = cartaoService;
    }

    @PostMapping
    public ResponseEntity<?> realizarTransacao(@RequestBody TransacaoRequest request) {
        cartaoService.realizarTransacao(request);
        return ResponseEntity.status(HttpStatus.CREATED).body("OK");
    }
}