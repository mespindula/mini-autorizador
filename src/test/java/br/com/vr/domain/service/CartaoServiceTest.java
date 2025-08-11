package br.com.vr.domain.service;

import br.com.vr.application.dto.request.CartaoRequest;
import br.com.vr.application.dto.request.TransacaoRequest;
import br.com.vr.domain.exception.CartaoExistenteException;
import br.com.vr.domain.exception.CartaoInexistenteException;
import br.com.vr.domain.exception.SaldoInsuficienteException;
import br.com.vr.domain.exception.SenhaInvalidaException;
import br.com.vr.domain.model.Cartao;
import br.com.vr.infrastructure.persistence.document.CartaoDocument;
import br.com.vr.infrastructure.persistence.repository.CartaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CartaoServiceTest {

    @Mock
    private CartaoRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private MongoOperations mongoOperations;

    @InjectMocks
    private CartaoService cartaoService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void deveCriarCartaoQuandoNaoExistir() {
        CartaoRequest request = new CartaoRequest();
        request.setNumero("1234567890123456");
        request.setSenha("1234");
        BigDecimal saldoInicial = new BigDecimal("500.00");

        when(repository.findByNumero(request.getNumero())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(request.getSenha())).thenReturn("hashed123");

        CartaoDocument savedDocument = new CartaoDocument();
        savedDocument.setNumero(request.getNumero());
        savedDocument.setSenhaHash("hashed123");
        savedDocument.setSaldo(saldoInicial);

        when(repository.save(any(CartaoDocument.class))).thenReturn(savedDocument);

        var cartao = cartaoService.criarCartao(request);

        assertEquals(request.getNumero(), cartao.getNumeroCartao());
        assertEquals(saldoInicial, cartao.getSaldo());

        verify(repository, times(1)).findByNumero(request.getNumero());
        verify(repository, times(1)).save(any(CartaoDocument.class));
    }

    @Test
    void deveLancarExcecaoEmCriarCartaoSeCartaoExistir() {
        CartaoRequest request = new CartaoRequest();
        request.setNumero("1234567890123456");
        request.setSenha("1234");

        when(repository.findByNumero(request.getNumero())).thenReturn(Optional.of(new CartaoDocument()));

        assertThrows(CartaoExistenteException.class, () -> cartaoService.criarCartao(request));

        verify(repository, times(1)).findByNumero(request.getNumero());
        verify(repository, never()).save(any());
    }

    @Test
    void deveRetornarSaldoSeCartaoExistir() {
        String numero = "1234567890123456";
        CartaoDocument doc = new CartaoDocument();
        doc.setNumero(numero);
        doc.setSaldo(BigDecimal.valueOf(300));

        when(repository.findByNumero(numero)).thenReturn(Optional.of(doc));

        BigDecimal saldo = cartaoService.obterSaldo(numero);

        assertEquals(BigDecimal.valueOf(300), saldo);
    }

    @Test
    void deveLancarExcecaoAoObterSaldoSeCartaoNaoExistir() {
        when(repository.findByNumero(anyString())).thenReturn(Optional.empty());

        assertThrows(CartaoInexistenteException.class, () -> cartaoService.obterSaldo("1234"));
    }

    @Test
    void deveAtualizarSaldoQuandoRealizarTransacao() {
        String numero = "1234567890123456";
        String senha = "1234";
        BigDecimal valor = BigDecimal.TEN;

        CartaoDocument cartao = new CartaoDocument();
        cartao.setNumero(numero);
        cartao.setSenhaHash("hashed");
        cartao.setSaldo(new BigDecimal("100.00"));

        TransacaoRequest request = new TransacaoRequest();
        request.setNumero(numero);
        request.setSenha(senha);
        request.setValor(valor);

        when(repository.findByNumero(numero)).thenReturn(Optional.of(cartao));
        when(passwordEncoder.matches(senha, cartao.getSenhaHash())).thenReturn(true);

        CartaoDocument cartaoAtualizado = new CartaoDocument();
        cartaoAtualizado.setNumero(numero);
        cartaoAtualizado.setSenhaHash("hashed");
        cartaoAtualizado.setSaldo(cartao.getSaldo().subtract(valor));

        when(repository.debitarSaldoSeSuficiente(numero, valor)).thenReturn(cartaoAtualizado);

        Cartao resultado = cartaoService.realizarTransacao(request);

        assertEquals(new BigDecimal("90.00"), resultado.getSaldo());
        verify(repository, times(1)).debitarSaldoSeSuficiente(numero, valor);
    }




    @Test
    void deveLancarSeCartaoNaoExistirQuandoRealizarTransacao() {
        TransacaoRequest request = new TransacaoRequest();
        request.setNumero("1234");
        request.setSenha("1234");
        request.setValor(BigDecimal.TEN);

        when(repository.findByNumero(anyString())).thenReturn(Optional.empty());

        assertThrows(CartaoInexistenteException.class, () -> cartaoService.realizarTransacao(request));
    }

    @Test
    void deveLancarSeSenhaInvalidaQuandoRealizarTransacao() {
        String numero = "1234567890123456";
        CartaoDocument doc = new CartaoDocument();
        doc.setNumero(numero);
        doc.setSenhaHash("hashed");

        TransacaoRequest request = new TransacaoRequest();
        request.setNumero(numero);
        request.setSenha("wrongSenha");
        request.setValor(BigDecimal.TEN);

        when(repository.findByNumero(numero)).thenReturn(Optional.of(doc));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        assertThrows(SenhaInvalidaException.class, () -> cartaoService.realizarTransacao(request));
    }

    @Test
    void deveLancarSeSaldoInsuficienteQuandoRealizarTransacao() {
        String numero = "1234567890123456";
        String senha = "1234";
        BigDecimal valor = BigDecimal.TEN;

        CartaoDocument doc = new CartaoDocument();
        doc.setNumero(numero);
        doc.setSenhaHash("hashed");
        doc.setSaldo(BigDecimal.valueOf(5));

        TransacaoRequest request = new TransacaoRequest();
        request.setNumero(numero);
        request.setSenha(senha);
        request.setValor(valor);

        when(repository.findByNumero(numero)).thenReturn(Optional.of(doc));
        when(passwordEncoder.matches(senha, doc.getSenhaHash())).thenReturn(true);

        when(mongoOperations.findAndModify(any(Query.class), any(Update.class), eq(CartaoDocument.class))).thenReturn(null);

        assertThrows(SaldoInsuficienteException.class, () -> cartaoService.realizarTransacao(request));
        verify(repository, times(1)).debitarSaldoSeSuficiente(numero, valor);
    }
}
