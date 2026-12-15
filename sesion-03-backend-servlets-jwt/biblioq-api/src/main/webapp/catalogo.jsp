<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>BiblioQ</title>
</head>
<body>
<h1>Catálogo de BiblioQ</h1>

<form method="get">
    <input name="q" placeholder="Título o ISBN" value="<c:out value='${param.q}'/>">
    <button>Buscar</button>
</form>

<c:if test="${not empty param.q}">
    <p>Resultados para: <c:out value="${param.q}"/></p>
</c:if>

<table border="1">
    <thead><tr><th>Título</th><th>Editorial</th><th>Año</th><th>Categoría</th></tr></thead>
    <tbody id="filas"></tbody>
</table>

<script>
    const q = new URLSearchParams(location.search).get('q') ?? '';
    fetch('api/libros?q=' + encodeURIComponent(q))
        .then(r => r.json())
        .then(libros => {
            const filas = document.getElementById('filas');
            for (const l of libros) {
                const tr = document.createElement('tr');
                for (const valor of [l.titulo, l.editorial, l.anio, l.categoria]) {
                    const td = document.createElement('td');
                    td.textContent = valor;
                    tr.appendChild(td);
                }
                filas.appendChild(tr);
            }
        });
</script>
</body>
</html>
