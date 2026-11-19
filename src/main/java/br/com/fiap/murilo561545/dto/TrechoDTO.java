package br.com.fiap.murilo561545.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TrechoDTO {

    private Long id;

    @NotBlank(message = "Informe o logradouro.")
    @Size(max = 120, message = "O logradouro deve ter no máximo 120 caracteres.")
    private String logradouro;

    @NotBlank(message = "Escolha o tipo de calçada.")
    @Size(max = 20, message = "O tipo de calçada deve ter no máximo 20 caracteres.")
    private String tipoCalcada;

    @NotNull(message = "Informe a altitude.")
    @Min(value = 0, message = "A altitude deve estar entre 0 e 2000 m.")
    @Max(value = 2000, message = "A altitude deve estar entre 0 e 2000 m.")
    private Integer altitude;

    @NotNull(message = "Escolha o bairro.")
    private Long bairroId;

    private String bairroNome;
}
