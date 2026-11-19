package br.com.fiap.murilo561545.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import org.springframework.format.annotation.DateTimeFormat;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class LeituraDTO {

    private Long id;

    @NotNull(message = "Escolha o trecho.")
    private Long trechoId;

    @NotNull(message = "Informe a data e a hora da leitura.")
    @PastOrPresent(message = "A data e hora não pode estar no futuro.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime dataHora;

    @NotNull(message = "Informe a lâmina de água.")
    @Min(value = 0, message = "A lâmina deve estar entre 0 e 300 cm.")
    @Max(value = 300, message = "A lâmina deve estar entre 0 e 300 cm.")
    private Integer laminaCm;

    private String status;

    private String trechoDescricao;
}
