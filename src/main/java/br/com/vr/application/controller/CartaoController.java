package br.com.vr.application.controller;

import br.com.vr.application.dto.request.CartaoRequest;
import br.com.vr.application.dto.response.CartaoResponse;
import br.com.vr.application.mapper.CartaoMapper;
import br.com.vr.domain.service.CartaoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cartoes")
public class CartaoController implements CartaoApi {

    private final CartaoService cartaoService;

    public CartaoController(CartaoService cartaoService) {
        this.cartaoService = cartaoService;
    }

    @PostMapping
    public ResponseEntity<CartaoResponse> criarCartao(@RequestBody CartaoRequest request) {
        CartaoResponse response = CartaoMapper.toResponse(cartaoService.criarCartao(request));
        response.setSenha(request.getSenha());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{numeroCartao}")
    public ResponseEntity<?> obterSaldo(@PathVariable String numeroCartao) {
        return ResponseEntity.status(HttpStatus.OK).body(cartaoService.obterSaldo(numeroCartao));
    }

}
