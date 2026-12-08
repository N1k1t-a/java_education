<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="heading" value="${editing ? 'Редактирование статьи' : 'Добавление статьи'}" />
<c:set var="fields" value="${empty form ? article : form}" />

<!doctype html>
<html lang="ru">
<head>
    <title><c:out value="${heading}" /></title>
</head>
<body>
    <h1><c:out value="${heading}" /></h1>

    <c:if test="${not empty error}">
        <p><c:out value="${error}" /></p>
    </c:if>

    <form method="post"
          action="${pageContext.request.contextPath}/articles/${editing ? article.id : 'new'}${editing ? '/edit' : ''}"
          enctype="${editing ? 'application/x-www-form-urlencoded' : 'multipart/form-data'}">
        <p>
            <label>Название
                <input type="text" name="title" value="<c:out value='${fields.title}' />" required>
            </label>
        </p>
        <p>
            <label>Авторы
                <input type="text" name="authors" value="<c:out value='${fields.authors}' />" maxlength="150" required>
            </label>
        </p>
        <p>
            <label>Тема
                <input type="text" name="topic" value="<c:out value='${fields.topic}' />" required>
            </label>
        </p>
        <p>
            <label>Ключевые слова и фразы через запятую
                <input type="text" name="keywords" value="<c:out value='${fields.keywords}' />" maxlength="200" required>
            </label>
        </p>
        <p>
            <label>Год публикации
                <input type="number" name="publicationYear" value="<c:out value='${fields.publicationYear}' />" min="1" required>
            </label>
        </p>
        <c:choose>
            <c:when test="${editing}">
                <c:if test="${not empty article.pdfName}">
                    <p>Прикреплённый PDF: <c:out value="${article.pdfName}" /></p>
                </c:if>
            </c:when>
            <c:otherwise>
                <p>
                    <label>PDF-файл
                        <input type="file" name="pdf" accept="application/pdf,.pdf" required>
                    </label>
                </p>
            </c:otherwise>
        </c:choose>
        <button type="submit">Сохранить</button>
    </form>

    <c:choose>
        <c:when test="${editing}">
            <p><a href="${pageContext.request.contextPath}/articles/${article.id}">Вернуться к статье</a></p>
        </c:when>
        <c:otherwise>
            <p><a href="${pageContext.request.contextPath}/articles">Вернуться в каталог</a></p>
        </c:otherwise>
    </c:choose>
</body>
</html>
