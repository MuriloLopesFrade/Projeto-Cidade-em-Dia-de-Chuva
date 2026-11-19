# Cidade em Dia de Chuva — murilo561545

Global Solution 2026.2 · FIAP · Sistemas de Informação (2º ano) · Tema CitizenTech

Aplicação web em Spring Boot + Oracle da FIAP para cadastrar bairros e trechos de calçada,
registrar as leituras dos sensores de nível de água e consultar o painel de cada bairro.

## Integrantes

| Nome                 | RM     |
|----------------------|--------|
| Murilo Lopes Frade   | 561545 |
| Rafael Ramos Cesario | 564354 |
| Eduardo Moreira      | 556183 |

**RM da equipe:** 561545 + 564354 + 556183 = **1682082**

## Parâmetros da equipe (rm = 1682082)

| Parâmetro | Cálculo                        | Resultado                                                   |
|-----------|--------------------------------|-------------------------------------------------------------|
| P1        | 1682082 % 1000 = 82            | prefixo **GS082** (tabelas GS082_BAIRRO, GS082_TRECHO, GS082_LEITURA) |
| P2        | 10 + 2 * (1682082 % 4) = 10 + 2 * 2 | **L = 14 cm** (atenção a partir de 7 cm)               |
| P3        | (1682082 / 10) % 3 = 168208 % 3 = 1 | **populacao** (Integer, obrigatório, maior ou igual a 0) |
| P4        | (1682082 / 100) % 3 = 16820 % 3 = 2 | **nome do bairro (A a Z) e, no empate, logradouro**    |
| P5        | (1682082 / 1000) % 2 = 1682 % 2 = 0 | **bloquear** a exclusão de trecho com leituras         |

## Versão escolhida

**Versão web (HTML com Thymeleaf)** — controllers com `@Controller`.

## Forma dos DTOs

**Um único DTO por entidade** (`BairroDTO`, `TrechoDTO`, `LeituraDTO`), escritos como classes comuns
com Lombok (`@Getter`, `@Setter`, `@NoArgsConstructor`). O `PainelItemDTO` também é uma classe comum.
Nos relacionamentos, o DTO guarda o id (`bairroId`, `trechoId`) e um texto para exibição
(`bairroNome`, `trechoDescricao`).

## Tecnologias

Java 21 · Maven · Spring Boot 3.5 · Spring Web · Thymeleaf · Spring Data JPA · Bean Validation ·
Spring Boot DevTools · Lombok · Oracle (ojdbc11). Mappers escritos à mão (sem MapStruct/ModelMapper),
sem JPQL/`@Query`/SQL nativo e sem `enum`.

## Organização

```
br.com.fiap.murilo561545
├── domain       Bairro, Trecho, Leitura (entidades JPA)
├── dto          BairroDTO, TrechoDTO, LeituraDTO, PainelItemDTO
├── mapper       BairroMapper, TrechoMapper, LeituraMapper
├── repository   BairroRepository, TrechoRepository, LeituraRepository
├── service      BairroService, TrechoService, LeituraService, PainelService (+ exceções)
└── controller   HomeController, BairroController, TrechoController, LeituraController, TratadorDeErros
```

Regras de negócio (todas nos services):

- **R1** — `LeituraService.calcularStatus(int laminaCm)`: ALERTA se lâmina ≥ 14; ATENCAO se 7 ≤ lâmina < 14; NORMAL se lâmina < 7. Recalculado também na alteração.
- **R2** — `BairroService.excluir`: bairro com trechos não pode ser excluído.
- **R3** — `TrechoService.excluir`: trecho com leituras não pode ser excluído (P5 = 0).

## Como executar

1. Defina as variáveis de ambiente no IntelliJ (*Run > Edit Configurations > Environment variables*):
   `DB_USER=rmXXXXXX;DB_PASSWORD=sua_senha`
2. Rode a classe `Murilo561545Application`.
3. Acesse <http://localhost:8080>.

Com `ddl-auto=update`, o Hibernate cria as tabelas na primeira execução. Para conferir no SQL Developer:

```sql
SELECT table_name FROM user_tables WHERE table_name LIKE 'GS082%';
```

O usuário e a senha do banco **não** estão no repositório: vão somente no arquivo `credenciais.txt`,
enviado pelo portal (ele está no `.gitignore`).
