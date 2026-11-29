# Busca e filtragem

Implementação proposta com base no tema da atividade; o enunciado completo não pôde ser recuperado.

- GET `/livros/html` aceita `busca`, `autor`, `ano`, `precoMin`, `precoMax` e `ordem`.
- Busca parcial por título ou autor, combinada com filtros opcionais.
- JdbcTemplate utiliza parâmetros para os valores e lista de colunas permitidas para ordenação.
- O formulário mantém valores, permite limpar filtros e informa quando não há resultados.
- As migrações e as regras de sessão originais foram preservadas.

## Testes manuais sugeridos (não executados)

1. Abrir o acervo sem filtros.
2. Buscar parte de um título ou autor existente.
3. Combinar busca, ano e intervalo de preços.
4. Ordenar por preço e verificar a manutenção dos filtros.
5. Buscar termo inexistente.
6. Informar preço mínimo superior ao máximo.
7. Usar ordem inválida e caracteres especiais na busca.
8. Limpar filtros.
9. Verificar o redirecionamento ao login nas rotas administrativas sem sessão.

A execução com Maven e MySQL não foi realizada neste ambiente.
