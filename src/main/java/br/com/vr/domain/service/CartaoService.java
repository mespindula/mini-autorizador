package br.com.vr.domain.service;

import br.com.vr.application.dto.request.CartaoRequest;
import br.com.vr.application.dto.request.TransacaoRequest;
import br.com.vr.application.mapper.CartaoMapper;
import br.com.vr.domain.exception.CartaoExistenteException;
import br.com.vr.domain.model.Cartao;
import br.com.vr.domain.exception.CartaoInexistenteException;
import br.com.vr.domain.exception.SaldoInsuficienteException;
import br.com.vr.domain.exception.SenhaInvalidaException;
import br.com.vr.infrastructure.persistence.document.CartaoDocument;
import br.com.vr.infrastructure.persistence.repository.CartaoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Service responsável por concentrar as regras de negócio do Mini Autorizador da VR Benefícios.
 *
 * Regras implementadas:
 * <ul>
 *     <li>Criação de um novo cartão com saldo inicial fixo de R$ 500,00</li>
 *     <li>Consulta de saldo de um cartão existente</li>
 *     <li>Autorização de transações aplicando as regras:
 *         <ul>
 *             <li>O cartão deve existir no sistema</li>
 *             <li>A senha informada deve ser a correta</li>
 *             <li>O saldo disponível deve ser suficiente para a transação</li>
 *         </ul>
 *     </li>
 *     <li>Atualização do saldo em caso de autorização de transação</li>
 *     <li>Tratamento de concorrência usando transações do banco (pessimistic/optimistic lock)</li>
 * </ul>
 */
@Service
public class CartaoService {

    private static final Logger logger = LoggerFactory.getLogger(CartaoService.class);
    private static final BigDecimal SALDO_INICIAL = new BigDecimal("500.00");

    private final CartaoRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final MongoOperations mongoOperations;

    public CartaoService(CartaoRepository repository,
                         PasswordEncoder passwordEncoder,
                         MongoOperations mongoOperations) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.mongoOperations = mongoOperations;
    }

    /**
     * Cria um novo cartão com saldo inicial fixo.
     * @param request dados do cartão a ser criado
     * @return Cartao criado
     * @throws CartaoExistenteException se cartão com o número já existir
     */
    public Cartao criarCartao(CartaoRequest request) {
        logger.info("Iniciando criação do cartão para número informado (não logado por segurança).");
        Optional<CartaoDocument> existing = repository.findByNumero(request.getNumero());
        if (existing.isPresent()) {
            logger.info("Falha ao criar cartão: cartão com ID {} já existe.", existing.get().getId());
            throw new CartaoExistenteException(existing.get().getId());
        }

        String senhaHash = passwordEncoder.encode(request.getSenha());
        CartaoDocument cartaoDocument = CartaoMapper.toDocument(request.getNumero(), senhaHash, SALDO_INICIAL);
        repository.save(cartaoDocument);

        Cartao cartao = CartaoMapper.toModel(cartaoDocument);
        logger.info("Cartão criado com sucesso com ID {} e saldo inicial de R$ {}", cartaoDocument.getId(), SALDO_INICIAL);
        return cartao;
    }

    /**
     * Retorna o saldo atual do cartão.
     * @param numeroCartao número do cartão
     * @return saldo disponível
     * @throws CartaoInexistenteException se cartão não for encontrado
     */
    public BigDecimal obterSaldo(String numeroCartao) {
        logger.info("Consultando saldo para cartão com número não logado por segurança.");
        CartaoDocument cartao = repository.findByNumero(numeroCartao)
                .orElseThrow(() -> {
                    logger.info("Cartão não encontrado para consulta de saldo.");
                    return new CartaoInexistenteException();
                });
        logger.info("Saldo consultado com sucesso para cartão ID {}.", cartao.getId());
        return cartao.getSaldo();
    }

    /**
     * Realiza uma transação de débito no cartão após validações.
     * @param request dados da transação
     * @return cartão atualizado
     * @throws CartaoInexistenteException se cartão não existir
     * @throws SenhaInvalidaException se senha não corresponder
     * @throws SaldoInsuficienteException se saldo for insuficiente
     */
    public Cartao realizarTransacao(TransacaoRequest request) {
        logger.info("Iniciando transação para cartão com número não logado, valor R$ {}", request.getValor());

        CartaoDocument cartaoDocument = repository.findByNumero(request.getNumero())
                .orElseThrow(() -> {
                    logger.info("Falha na transação: cartão não encontrado.");
                    return new CartaoInexistenteException("CARTAO_INEXISTENTE");
                });

        if (!passwordEncoder.matches(request.getSenha(), cartaoDocument.getSenhaHash())) {
            logger.info("Falha na transação: senha inválida para cartão ID {}.", cartaoDocument.getId());
            throw new SenhaInvalidaException();
        }

        CartaoDocument cartaoAtualizado = repository.debitarSaldoSeSuficiente(request.getNumero(), request.getValor());

        if (cartaoAtualizado == null) {
            logger.info("Falha na transação: saldo insuficiente para cartão ID {}.", cartaoDocument.getId());
            throw new SaldoInsuficienteException();
        }

        logger.info("Transação realizada com sucesso para cartão ID {}, valor R$ {}", cartaoAtualizado.getId(), request.getValor());

        return CartaoMapper.toModel(cartaoAtualizado);
    }
}
