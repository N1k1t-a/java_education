<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!doctype html>
<html lang="ru">
<head>
    <title>Карточка статьи</title>
</head>
<body>
    <h1><c:out value="${article.title}" /></h1>
    <p>Авторы: <c:out value="${article.authors}" /></p>
    <p>Тема: <c:out value="${article.topic}" /></p>
    <p>Ключевые слова: <c:out value="${article.keywords}" /></p>
    <p>Год публикации: <c:out value="${article.publicationYear}" /></p>

    <c:choose>
        <c:when test="${not empty article.pdfName}">
            <p>PDF: <c:out value="${article.pdfName}" /></p>
            <p><a href="${pageContext.request.contextPath}/articles/${article.id}/pdf">Скачать PDF</a></p>
        </c:when>
        <c:otherwise>
            <p>PDF не прикреплён.</p>
        </c:otherwise>
    </c:choose>

    <p><a href="${pageContext.request.contextPath}/articles/${article.id}/edit">Редактировать</a></p>
    <p><a href="${pageContext.request.contextPath}/articles/${article.id}/delete">Удалить</a></p>
    <p><a href="${pageContext.request.contextPath}/articles">Вернуться в каталог</a></p>
</body>
</html>
