package br.com.estanteweb;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class LivroRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final List<String> COLUNAS_PERMITIDAS =
        List.of("titulo", "autor", "ano", "preco");

    public List<Livro> listarTodos() {
        String sql = "SELECT * FROM livro";
        return deLinhas(jdbcTemplate.queryForList(sql));
    }

    public List<Livro> listarOrdenadoPor(String coluna) {
        return buscar(null, null, null, null, null, coluna);
    }

    public List<Livro> buscar(String busca, String autor, Integer ano,
            java.math.BigDecimal precoMin, java.math.BigDecimal precoMax, String ordem) {
        StringBuilder sql = new StringBuilder("SELECT * FROM livro WHERE 1=1");
        List<Object> parametros = new ArrayList<>();
        if (busca != null && !busca.isBlank()) {
            sql.append(" AND (LOWER(titulo) LIKE LOWER(?) ESCAPE '!' OR LOWER(autor) LIKE LOWER(?) ESCAPE '!')");
            String termo = padraoBusca(busca);
            parametros.add(termo);
            parametros.add(termo);
        }
        if (autor != null && !autor.isBlank()) {
            sql.append(" AND LOWER(autor) LIKE LOWER(?) ESCAPE '!'");
            parametros.add(padraoBusca(autor));
        }
        if (ano != null) {
            sql.append(" AND ano = ?");
            parametros.add(ano);
        }
        if (precoMin != null) {
            sql.append(" AND preco >= ?");
            parametros.add(precoMin);
        }
        if (precoMax != null) {
            sql.append(" AND preco <= ?");
            parametros.add(precoMax);
        }
        if (ordem != null && COLUNAS_PERMITIDAS.contains(ordem)) {
            sql.append(" ORDER BY ").append(ordem).append(", id");
        } else {
            sql.append(" ORDER BY id");
        }
        return deLinhas(jdbcTemplate.queryForList(sql.toString(), parametros.toArray()));
    }

    private String padraoBusca(String texto) {
        return "%" + texto.trim().replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }

    public Livro buscarPorId(Long id) {
        String sql = "SELECT * FROM livro WHERE id = ?";
        List<Map<String, Object>> linhas = jdbcTemplate.queryForList(sql, id);

        if (linhas.isEmpty()) {
            return null;
        }
        return Livro.deMap(linhas.get(0));
    }

    public void salvar(Livro livro) {
        String sql = "INSERT INTO livro (titulo, autor, ano, preco) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql,
            livro.getTitulo(), livro.getAutor(), livro.getAno(), livro.getPreco());
    }

    public void atualizar(Livro livro) {
    String sql = "UPDATE livro SET titulo = ?, autor = ?, ano = ?, preco = ? WHERE id = ?";
    jdbcTemplate.update(sql,
        livro.getTitulo(), livro.getAutor(), livro.getAno(), livro.getPreco(), livro.getId());
}

    public void excluir(Long id) {
        String sql = "DELETE FROM livro WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    private List<Livro> deLinhas(List<Map<String, Object>> linhas) {
        List<Livro> livros = new ArrayList<>();
        for (Map<String, Object> linha : linhas) {
            livros.add(Livro.deMap(linha));
        }
        return livros;
    }
}
