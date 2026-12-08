<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!doctype html>
<html lang="ru">
<head>
    <title>Регистрация</title>
</head>
<body>
    <h1>Регистрация</h1>

    <c:if test="${not empty error}">
        <p><c:out value="${error}" /></p>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/register">
        <p>
            <label>Логин
                <input type="text" name="login" maxlength="150" autocomplete="username" required>
            </label>
        </p>
        <p>
            <label>Пароль
                <input type="password" name="password" maxlength="300" autocomplete="new-password" required>
            </label>
        </p>
        <button type="submit">Зарегистрироваться</button>
    </form>

    <p><a href="${pageContext.request.contextPath}/login">Вернуться ко входу</a></p>
</body>
</html>
