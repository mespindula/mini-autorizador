package br.com.vr.application.controller;

import br.com.vr.application.dto.request.CartaoRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "Cartão", description = "API para gerenciamento de cartões")
public interface CartaoApi {

    @Operation(summary = "Cria um novo cartão com saldo inicial",
            description = "Cria um cartão com número e senha informados, inicializando saldo com valor fixo.")
    ResponseEntity<?> criarCartao(@RequestBody CartaoRequest request);

    @Operation(summary = "Consulta saldo de um cartão",
            description = "Consulta o saldo disponível do cartão identificado pelo número informado.")
    ResponseEntity<?> obterSaldo(@PathVariable String numeroCartao);
}
