package br.com.fiap.murilo561545.dto;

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
public class BairroDTO {

    private Long id;

    @NotBlank(message = "Informe o nome do bairro.")
    @Size(max = 80, message = "O nome deve ter no máximo 80 caracteres.")
    private String nome;

    @NotBlank(message = "Escolha a zona do bairro.")
    @Size(max = 10, message = "A zona deve ter no máximo 10 caracteres.")
    private String zona;

    @NotNull(message = "Informe a população do bairro.")
    @Min(value = 0, message = "A população deve ser maior ou igual a 0.")
    private Integer populacao;
}
