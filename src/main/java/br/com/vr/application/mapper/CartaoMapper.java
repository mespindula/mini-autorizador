package br.com.vr.application.mapper;

import br.com.vr.application.dto.response.CartaoResponse;
import br.com.vr.domain.model.Cartao;
import br.com.vr.infrastructure.persistence.document.CartaoDocument;

import java.math.BigDecimal;

public class CartaoMapper {

    public static CartaoDocument toDocument(String numeroCartao, String senhaHash, BigDecimal saldoInicial) {
        return CartaoDocument.builder()
                .numero(numeroCartao)
                .senhaHash(senhaHash)
                .saldo(saldoInicial)
                .build();
    }

    public static Cartao toModel(CartaoDocument document) {
        return Cartao.builder()
                .numeroCartao(document.getNumero())
                .saldo(document.getSaldo())
                .build();
    }

    public static CartaoResponse toResponse(Cartao cartao) {
        return new CartaoResponse(cartao.getNumeroCartao(), cartao.getSenha());
    }

}
