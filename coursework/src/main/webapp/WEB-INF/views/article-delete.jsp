<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!doctype html>
<html lang="ru">
<head>
    <title>Удаление статьи</title>
</head>
<body>
    <h1>Удаление статьи</h1>
    <p>Удалить статью «<c:out value="${article.title}" />»?</p>
    <p>Статья и прикреплённый PDF будут удалены.</p>

    <form method="post" action="${pageContext.request.contextPath}/articles/${article.id}/delete">
        <button type="submit">Подтвердить удаление</button>
    </form>
    <p><a href="${pageContext.request.contextPath}/articles/${article.id}">Отмена</a></p>
</body>
</html>
