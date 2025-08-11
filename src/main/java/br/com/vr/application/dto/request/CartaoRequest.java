package br.com.vr.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartaoRequest {

    @NotBlank
    @Pattern(regexp = "\\d{16}")
    private String numero;

    @NotBlank
    @Pattern(regexp = "\\d{4}")
    private String senha;
}