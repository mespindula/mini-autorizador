package br.com.vr.infrastructure.persistence.repository;

import br.com.vr.infrastructure.persistence.document.CartaoDocument;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DataMongoTest
@ActiveProfiles("test")
class CartaoRepositoryImplIntegrationTest {

    @Autowired
    private CartaoRepository repository;

    @Autowired
    private MongoOperations mongoOperations;

    @BeforeEach
    void setup() {
        mongoOperations.dropCollection(CartaoDocument.class);

        CartaoDocument cartao = CartaoDocument.builder()
                .numero("1234567890123456")
                .saldo(new BigDecimal("110.00"))
                .build();

        mongoOperations.save(cartao);
    }

    @Test
    void deveDebitarSaldoSeSuficiente() {
        BigDecimal valorDebito = new BigDecimal("10.00");

        CartaoDocument cartaoAtualizado = repository.debitarSaldoSeSuficiente("1234567890123456", valorDebito);

        assertNotNull(cartaoAtualizado, "Deve retornar o cartão atualizado");
        assertEquals(new BigDecimal("100.00"), cartaoAtualizado.getSaldo(), "Saldo deve ser debitado corretamente");
    }

    @Test
    void naoDebitaSeSaldoInsuficiente() {
        BigDecimal valorDebito = new BigDecimal("200.00"); // maior que o saldo

        CartaoDocument cartaoAtualizado = repository.debitarSaldoSeSuficiente("1234567890123456", valorDebito);

        assertNull(cartaoAtualizado, "Deve retornar null quando saldo insuficiente");
    }
}
