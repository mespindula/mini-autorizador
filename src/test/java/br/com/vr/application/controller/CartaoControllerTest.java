package br.com.vr.application.controller;

import br.com.vr.application.dto.request.CartaoRequest;
import br.com.vr.domain.exception.CartaoExistenteException;
import br.com.vr.domain.exception.CartaoInexistenteException;
import br.com.vr.domain.model.Cartao;
import br.com.vr.domain.service.CartaoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CartaoController.class)
class CartaoControllerTest {

    @MockBean
    private CartaoService cartaoService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private CartaoRequest request;

    private static final BigDecimal SALDO_INICIAL = new BigDecimal("500.00");

    @BeforeEach
    void setup() {
        request = new CartaoRequest();
        request.setNumero("1234567890123456");
        request.setSenha("1234");
    }

    @Test
    @WithMockUser
    void criarCartaoComSucesso() throws Exception {
        Cartao cartao = new Cartao();
        cartao.setNumeroCartao(request.getNumero());
        cartao.setSaldo(SALDO_INICIAL);

        when(cartaoService.criarCartao(any(CartaoRequest.class))).thenReturn(cartao);

        mockMvc.perform(post("/cartoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numeroCartao").value(request.getNumero()));
    }

    @Test
    @WithMockUser
    void criarCartaoComCartaoExistente() throws Exception {
        when(cartaoService.criarCartao(any(CartaoRequest.class)))
                .thenThrow(new CartaoExistenteException("567"));

        mockMvc.perform(post("/cartoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(csrf()))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().string("Cartão já existente: 567"));
    }

    @Test
    @WithMockUser
    void obterSaldoComSucesso() throws Exception {
        when(cartaoService.obterSaldo(request.getNumero())).thenReturn(SALDO_INICIAL);

        mockMvc.perform(get("/cartoes/" + request.getNumero()))
                .andExpect(status().isOk())
                .andExpect(content().string(SALDO_INICIAL.toPlainString()));
    }

    @Test
    @WithMockUser
    void obterSaldoComCartaoInexistente() throws Exception {
        when(cartaoService.obterSaldo(request.getNumero()))
                .thenThrow(new CartaoInexistenteException());

        mockMvc.perform(get("/cartoes/" + request.getNumero()))
                .andExpect(status().isNotFound())
                .andExpect(content().string(""));
    }
}