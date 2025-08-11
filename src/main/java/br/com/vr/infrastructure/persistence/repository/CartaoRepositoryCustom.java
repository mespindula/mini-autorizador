package br.com.vr.infrastructure.persistence.repository;

import br.com.vr.infrastructure.persistence.document.CartaoDocument;

import java.math.BigDecimal;

public interface CartaoRepositoryCustom {
    CartaoDocument debitarSaldoSeSuficiente(String numeroCartao, BigDecimal valor);
}
