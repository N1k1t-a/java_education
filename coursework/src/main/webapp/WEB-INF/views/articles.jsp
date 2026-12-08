<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>

        <!doctype html>
        <html lang="ru">

        <head>
            <title>Каталог статей</title>
        </head>

        <body>
            <h1>Каталог статей</h1>
            <p><a href="${pageContext.request.contextPath}/articles/new">Добавить статью</a></p>
            <form method="post" action="${pageContext.request.contextPath}/logout">
                <button type="submit">Выйти</button>
            </form>

            <form method="get" action="${pageContext.request.contextPath}/articles">
                <p>
                    <label>Автор
                        <input type="text" name="author" value="<c:out value='${searchAuthor}' />">
                    </label>
                </p>
                <p>
                    <label>Тема
                        <input type="text" name="topic" value="<c:out value='${searchTopic}' />">
                    </label>
                </p>
                <p>
                    <label>Ключевые слова и фразы через запятую
                        <input type="text" name="keywords" value="<c:out value='${searchKeywords}' />">
                    </label>
                </p>
                <p>
                    <label>Сортировка
                        <select name="sort">
                            <option value="TITLE_ASC" ${currentSort eq 'TITLE_ASC' ? 'selected' : ''}>По названию: А–Я</option>
                            <option value="TITLE_DESC" ${currentSort eq 'TITLE_DESC' ? 'selected' : ''}>По названию: Я–А</option>
                            <option value="YEAR_ASC" ${currentSort eq 'YEAR_ASC' ? 'selected' : ''}>По году: сначала ранние</option>
                            <option value="YEAR_DESC" ${currentSort eq 'YEAR_DESC' ? 'selected' : ''}>По году: сначала поздние</option>
                        </select>
                    </label>
                </p>
                <button type="submit">Найти</button>
                <a href="${pageContext.request.contextPath}/articles">Сбросить</a>
            </form>

            <c:if test="${empty articles}">
                <p>Статьи не найдены.</p>
            </c:if>
            <c:forEach items="${articles}" var="article">
                <article>
                    <h2>
                        <a href="${pageContext.request.contextPath}/articles/${article.id}"><c:out value="${article.title}" /></a>
                    </h2>
                    <p>Авторы:
                        <c:out value="${article.authors}" />
                    </p>
                    <p>Тема:
                        <c:out value="${article.topic}" />
                    </p>
                    <p>Ключевые слова:
                        <c:out value="${article.keywords}"></c:out>
                    </p>
                    <p>Год публикации:
                        <c:out value="${article.publicationYear}" />
                    </p>
                </article>
            </c:forEach>

            <c:if test="${totalPages gt 1}">
                <nav aria-label="Страницы каталога">
                    <c:if test="${pageNumber gt 1}">
                        <c:url var="previousPageUrl" value="/articles">
                            <c:param name="author" value="${searchAuthor}" />
                            <c:param name="topic" value="${searchTopic}" />
                            <c:param name="keywords" value="${searchKeywords}" />
                            <c:param name="sort" value="${currentSort}" />
                            <c:param name="page" value="${pageNumber - 1}" />
                        </c:url>
                        <a href="<c:out value='${previousPageUrl}' />">Назад</a>
                    </c:if>
                    <span>Страница ${pageNumber} из ${totalPages}</span>
                    <c:if test="${pageNumber lt totalPages}">
                        <c:url var="nextPageUrl" value="/articles">
                            <c:param name="author" value="${searchAuthor}" />
                            <c:param name="topic" value="${searchTopic}" />
                            <c:param name="keywords" value="${searchKeywords}" />
                            <c:param name="sort" value="${currentSort}" />
                            <c:param name="page" value="${pageNumber + 1}" />
                        </c:url>
                        <a href="<c:out value='${nextPageUrl}' />">Вперёд</a>
                    </c:if>
                </nav>
            </c:if>

        </body>

        </html>
