package br.com.vr.application.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransacaoRequest {
    @NotBlank
    @Pattern(regexp = "\\d{16}")
    @JsonProperty("numero")
    private String numero;

    @NotBlank
    @Pattern(regexp = "\\d{4}")
    @JsonProperty("senha")
    private String senha;

    @DecimalMin("0.01")
    private BigDecimal valor;

}