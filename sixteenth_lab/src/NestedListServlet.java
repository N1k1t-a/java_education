import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(value = "/list", loadOnStartup = 1)
public class NestedListServlet extends HttpServlet {
    private final ArrayList<Group> groups = new ArrayList<>();

    @Override
    public void init() throws ServletException {
        InputStream source = getServletContext().getResourceAsStream("/WEB-INF/list.txt");
        if (source == null) {
            throw new ServletException("Не найден файл списка");
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(source, StandardCharsets.UTF_8))) {
            Group currentGroup = null;
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("* ")) {
                    currentGroup = new Group(line.substring(2));
                    groups.add(currentGroup);
                } else if (line.startsWith("    * ") && currentGroup != null) {
                    currentGroup.items.add(line.substring(6));
                } else if (!line.isBlank()) {
                    throw new ServletException("Некорректная строка списка: " + line);
                }
            }
        } catch (IOException e) {
            throw new ServletException("Не удалось прочитать список", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter page = response.getWriter();

        page.println("""
                <!doctype html>
                <html lang="ru">
                <head>
                    <meta charset="UTF-8">
                    <title>Двухуровневый список</title>
                    <script src="list.js" defer></script>
                </head>
                <body>

                <form id="add-form" action="list" method="post">
                    <label>Номер списка <input type="number" name="groupNumber" required></label>
                    <label>Название пункта <input type="text" name="itemName" required></label>
                    <button type="submit">Добавить</button>
                </form>

                <ol>
                 """);

        for (Group group : groups) {
            page.println("<li>" + group.name
                    + " <button type=\"button\" class=\"toggle\" aria-expanded=\"false\">[+]</button>");
            page.println("<ul hidden>");
            for (String item : group.items) {
                page.println("<li>" + item + "</li>");
            }
            page.println("</ul></li>");
        }

        page.println("</ol></body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        String groupNumber = request.getParameter("groupNumber");
        String itemName = request.getParameter("itemName");

        Integer group = Integer.parseInt(groupNumber);
        if (group == 0) {
            groups.add(new Group(itemName));
        } else if (group > 0 && group <= groups.size()) {
            groups.get(group - 1).items.add(itemName);
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Такого списка нет");
            return;
        }

        response.sendRedirect(request.getContextPath() + "/list");
    }
}
