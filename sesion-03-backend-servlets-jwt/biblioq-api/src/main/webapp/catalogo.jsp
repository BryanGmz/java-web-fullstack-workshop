<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>BiblioQ · Catálogo</title>
    <style>
        body { font-family: system-ui, sans-serif; max-width: 760px; margin: 2rem auto; }
        table { border-collapse: collapse; width: 100%; }
        td, th { border-bottom: 1px solid #ccc; padding: .4rem; text-align: left; }
        .cero { color: #b00; }
    </style>
</head>
<body>
<h1>Catálogo de BiblioQ</h1>
<p>Esta parte la arma JSP en el servidor para <c:out value="${pageContext.request.remoteAddr}"/>. La tabla la llena el navegador con <code>fetch</code>.</p>

<form id="buscador">
    <input name="q" id="q" placeholder="Título o ISBN" value="<c:out value='${param.q}'/>">
    <button>Buscar</button>
</form>

<c:if test="${not empty param.q}">
    <%-- TODO paso 8: escapar con c:out --%>
    <p>Resultados para: ${param.q}</p>
</c:if>

<table>
    <thead><tr><th>Título</th><th>Autores</th><th>Disponibles</th></tr></thead>
    <tbody id="filas"></tbody>
</table>

<script>
    const filas = document.getElementById('filas');

    async function cargar(q) {
        const resp = await fetch('api/libros?q=' + encodeURIComponent(q));
        const libros = await resp.json();
        filas.replaceChildren();
        for (const libro of libros) {
            const tr = document.createElement('tr');
            for (const valor of [libro.titulo, libro.autores, libro.disponibles]) {
                const td = document.createElement('td');
                td.textContent = valor;
                tr.appendChild(td);
            }
            if (libro.disponibles === 0) {
                tr.classList.add('cero');
            }
            filas.appendChild(tr);
        }
    }

    document.getElementById('buscador').addEventListener('submit', (e) => {
        e.preventDefault();
        const q = document.getElementById('q').value;
        history.replaceState(null, '', '?q=' + encodeURIComponent(q));
        cargar(q);
    });

    cargar(document.getElementById('q').value);
</script>
</body>
</html>
