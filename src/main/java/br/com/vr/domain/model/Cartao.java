package br.com.vr.domain.model;

import lombok.*;

import java.math.BigDecimal;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Cartao {
    private String numeroCartao;
    private String senha;
    private BigDecimal saldo;
}