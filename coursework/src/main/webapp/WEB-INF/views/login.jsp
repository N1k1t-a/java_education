<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>

        <!doctype html>
        <html lang="ru">

        <head>
            <title>Вход</title>
        </head>

        <body>
            <h1>
                Вход
            </h1>
            <c:if test="${not empty error}">
                <p>
                    <c:out value="${error}"></c:out>
                </p>
            </c:if>
            <form method="post" action="${pageContext.request.contextPath}/login">
                <p>
                    <label>Логин
                        <input type="text" name="login" required>
                    </label>
                </p>
                <p>

                    <label>Пароль
                        <input type="password" name="password" required>
                    </label>
                </p>
                <button type="submit">
                    Войти
                </button>
            </form>
            <p><a href="${pageContext.request.contextPath}/register">Зарегистрироваться</a></p>
        </body>

        </html>
