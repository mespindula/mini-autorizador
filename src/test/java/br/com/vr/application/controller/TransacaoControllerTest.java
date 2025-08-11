package br.com.vr.application.controller;

import br.com.vr.application.dto.request.TransacaoRequest;
import br.com.vr.domain.exception.CartaoInexistenteException;
import br.com.vr.domain.exception.SaldoInsuficienteException;
import br.com.vr.domain.exception.SenhaInvalidaException;
import br.com.vr.domain.model.Cartao;
import br.com.vr.domain.service.CartaoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransacaoController.class)
class TransacaoControllerTest {

    @MockitoBean
    private CartaoService cartaoService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void realizarTransacaoComSucesso() throws Exception {
        TransacaoRequest request = new TransacaoRequest();
        request.setNumero("1234567890123456");
        request.setSenha("1234");
        request.setValor(java.math.BigDecimal.TEN);

        Cartao cartaoMock = new Cartao();
        cartaoMock.setNumeroCartao(request.getNumero());
        cartaoMock.setSaldo(new BigDecimal("500.00"));

        when(cartaoService.realizarTransacao(any(TransacaoRequest.class))).thenReturn(cartaoMock);

        mockMvc.perform(post("/transacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(content().string("OK"));
    }


    @Test
    @WithMockUser
    void realizarTransacaoComSenhaInvalida() throws Exception {
        TransacaoRequest request = new TransacaoRequest();
        request.setNumero("1234567890123456");
        request.setSenha("1234");
        request.setValor(java.math.BigDecimal.TEN);

        doThrow(new SenhaInvalidaException()).when(cartaoService).realizarTransacao(any(TransacaoRequest.class));

        mockMvc.perform(post("/transacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(csrf()))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().string("SENHA_INVALIDA"));
    }

    @Test
    @WithMockUser
    void realizarTransacaoComCartaoInexistente() throws Exception {
        TransacaoRequest request = new TransacaoRequest();
        request.setNumero("0000000000000000");
        request.setSenha("1234");
        request.setValor(java.math.BigDecimal.TEN);

        doThrow(new CartaoInexistenteException("CARTAO_INEXISTENTE")).when(cartaoService).realizarTransacao(any(TransacaoRequest.class));

        mockMvc.perform(post("/transacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(csrf()))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().string("CARTAO_INEXISTENTE"));
    }

    @Test
    @WithMockUser
    void realizarTransacaoComSaldoInsuficiente() throws Exception {
        TransacaoRequest request = new TransacaoRequest();
        request.setNumero("1234567890123456");
        request.setSenha("1234");
        request.setValor(java.math.BigDecimal.TEN);

        doThrow(new SaldoInsuficienteException()).when(cartaoService).realizarTransacao(any(TransacaoRequest.class));

        mockMvc.perform(post("/transacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(csrf()))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().string("SALDO_INSUFICIENTE"));
    }
}
