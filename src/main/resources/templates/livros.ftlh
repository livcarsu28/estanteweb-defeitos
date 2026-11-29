<#include "cabecalho.ftlh">

<h1>Acervo</h1>
<form method="get" action="/livros/html">
    <fieldset>
        <legend>Buscar e filtrar livros</legend>
        <label>Busca por título ou autor: <input type="search" name="busca" value="${busca!}" placeholder="Digite uma palavra"></label>
        <label>Autor: <input type="search" name="autor" value="${autor!}"></label>
        <label>Ano: <input type="number" min="1" name="ano" value="${ano!}"></label>
        <label>Preço mínimo: <input type="number" min="0" step="0.01" name="precoMin" value="${precoMin!}"></label>
        <label>Preço máximo: <input type="number" min="0" step="0.01" name="precoMax" value="${precoMax!}"></label>
        <label>Ordenar por:
            <select name="ordem">
                <option value="">Padrão</option>
                <option value="titulo" <#if (ordem!"") == "titulo">selected</#if>>Título</option>
                <option value="autor" <#if (ordem!"") == "autor">selected</#if>>Autor</option>
                <option value="ano" <#if (ordem!"") == "ano">selected</#if>>Ano</option>
                <option value="preco" <#if (ordem!"") == "preco">selected</#if>>Preço</option>
            </select>
        </label>
        <button type="submit">Buscar</button>
        <a href="/livros/html">Limpar filtros</a>
    </fieldset>
</form>
<#if erro??><p class="erro">${erro}</p></#if>
<#if usuarioLogado??>
    <p><a href="/livros/novo">Cadastrar livro</a></p>
</#if>
<p>${livros?size} livro(s) no acervo.</p>
<#if livros?has_content>
<table>
    <tr><th>Título</th><th>Autor</th><th>Ano</th><th>Preço</th></tr>
    <#list livros as livro>
        <tr><td><a href="/livros/${livro.id?c}">${livro.titulo}</a></td><td>${livro.autor}</td><td>${livro.ano?c}</td><td>R$ ${livro.preco?string("0.00")}</td></tr>
    </#list>
</table>
<#elseif !erro??>
<p>Nenhum livro encontrado com os filtros informados.</p>
</#if>

</body>
</html>
