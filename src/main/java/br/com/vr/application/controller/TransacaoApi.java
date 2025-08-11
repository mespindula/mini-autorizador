package br.com.vr.application.controller;

import br.com.vr.application.dto.request.TransacaoRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "Transação", description = "API para realizar transações em cartões")
public interface TransacaoApi {

    @Operation(summary = "Realiza uma transação de débito em cartão",
            description = "Autoriza uma transação se as regras de saldo e senha forem atendidas.")
    ResponseEntity<?> realizarTransacao(@RequestBody TransacaoRequest request);
}
