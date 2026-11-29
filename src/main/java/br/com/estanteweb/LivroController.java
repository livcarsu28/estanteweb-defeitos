package br.com.estanteweb;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpSession;

@Controller
public class LivroController {

    @Autowired
    private LivroRepository repositorio;

    @GetMapping("/")
    public String inicio() {
        return "redirect:/livros/html";
    }

    @GetMapping("/livros/html")
    public String listarHtml(
            @RequestParam(defaultValue="") String busca,
            @RequestParam(defaultValue="") String autor,
            @RequestParam(defaultValue="") String ano,
            @RequestParam(defaultValue="") String precoMin,
            @RequestParam(defaultValue="") String precoMax,
            @RequestParam(defaultValue="") String ordem, Model model) {
        model.addAttribute("busca", busca);
        model.addAttribute("autor", autor);
        model.addAttribute("ano", ano);
        model.addAttribute("precoMin", precoMin);
        model.addAttribute("precoMax", precoMax);
        model.addAttribute("ordem", ordem);
        try {
            Integer anoFiltro = ano.isBlank() ? null : Integer.valueOf(ano.trim());
            java.math.BigDecimal minimo = precoMin.isBlank() ? null : new java.math.BigDecimal(precoMin.trim());
            java.math.BigDecimal maximo = precoMax.isBlank() ? null : new java.math.BigDecimal(precoMax.trim());
            if ((anoFiltro != null && anoFiltro <= 0) || (minimo != null && minimo.signum() < 0)
                    || (maximo != null && maximo.signum() < 0)
                    || (minimo != null && maximo != null && minimo.compareTo(maximo) > 0)) {
                throw new IllegalArgumentException();
            }
            model.addAttribute("livros", repositorio.buscar(busca, autor, anoFiltro, minimo, maximo, ordem));
        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", "Informe um ano positivo e preços válidos. O preço mínimo não pode superar o máximo.");
            model.addAttribute("livros", java.util.List.of());
        }
        return "livros";
    }

    @GetMapping("/livros/{id}")
public String exibir(@PathVariable Long id, Model model) {
    Livro livro = repositorio.buscarPorId(id);

    if (livro == null) {
        throw new ResponseStatusException(
            HttpStatus.NOT_FOUND, "Livro não encontrado");
    }

    model.addAttribute("livro", livro);
    return "livro";
}

        @GetMapping("/livros/novo")
        public String novo(HttpSession session, Model model) {
            if (session.getAttribute("usuarioLogado") == null) {
                return "redirect:/login";
            }
            return "livro-novo";
        }

    @PostMapping("/livros")
    public String criar(@RequestParam String titulo, @RequestParam String autor,
            @RequestParam int ano, @RequestParam double preco,
            HttpSession session, Model model) {

        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }

        if (titulo.isBlank() || autor.isBlank()) {
            model.addAttribute("erro", "Título e autor são obrigatórios.");
            return "livro-novo";
        }

        Livro livro = new Livro();
        livro.setTitulo(titulo);
        livro.setAutor(autor);
        livro.setAno(ano);
        livro.setPreco(preco);
        repositorio.salvar(livro);

        return "redirect:/livros/html";
    }

    @GetMapping("/livros/{id}/editar")
public String editar(@PathVariable Long id, HttpSession session, Model model) {

    if (session.getAttribute("usuarioLogado") == null) {
        return "redirect:/login";
    }

    Livro livro = repositorio.buscarPorId(id);

    if (livro == null) {
        return "redirect:/livros/html";
    }

    model.addAttribute("livro", livro);
    return "livro-editar";
}

    @PostMapping("/livros/{id}")
    public String alterar(@PathVariable Long id, @RequestParam String titulo,
            @RequestParam String autor, @RequestParam int ano,
            @RequestParam double preco, HttpSession session) {

        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }

        Livro livro = new Livro();
        livro.setId(id);
        livro.setTitulo(titulo);
        livro.setAutor(autor);
        livro.setAno(ano);
        livro.setPreco(preco);
        repositorio.atualizar(livro);

        return "redirect:/livros/" + id;
    }

    @GetMapping("/livros/{id}/excluir")
    public String confirmarExclusao(@PathVariable Long id, HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }

        Livro livro = repositorio.buscarPorId(id);

        if (livro == null) {
            return "redirect:/livros/html";
        }

        model.addAttribute("livro", livro);
        return "livro-excluir";
    }

    @PostMapping("/livros/{id}/excluir")
public String excluir(@PathVariable Long id, HttpSession session) {

    if (session.getAttribute("usuarioLogado") == null) {
        return "redirect:/login";
    }

    repositorio.excluir(id);
    return "redirect:/livros/html";
}
}
