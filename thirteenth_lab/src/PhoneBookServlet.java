import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet(value = "/phone-book", loadOnStartup = 1)
public class PhoneBookServlet extends HttpServlet {

    private PhoneBook phoneBook;

    @Override
    public void init() throws ServletException {
        String path = getServletContext().getRealPath("/WEB-INF/phones.txt");
        phoneBook = new PhoneBook(path);

        try {
            phoneBook.load();
        } catch (IOException e) {
            throw new ServletException("Не удалось загрузить записную книжку", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter page = response.getWriter();

        page.println("""
                <!doctype html>
                <html lang="ru">
                <head>
                    <meta charset="UTF-8">
                    <title>Записная книжка</title>
                </head>
                <body>
                    <h1>Записная книжка</h1>
                    <nav>
                        <a href="add-user.html">Добавить пользователя</a>
                        <a href="add-phone.html">Добавить телефон</a>
                    </nav>
                    <form action="phone-book" method="get">
                        <label>Имя <input type="text" name="search"></label>
                        <button type="submit">Найти</button>
                    </form>
                    <ul>
                """);

        String search = request.getParameter("search");

        if (search == null || search.isBlank()) {
            for (String entry : phoneBook.list()) {
                page.println("<li>" + entry + "</li>");
            }
        } else {
            String res = phoneBook.find(search.strip());
            if (res == null) {
                page.println("<li>Пользователь не найден</li>");
            } else {
                page.println("<li>" + res + "</li>");
            }

        }

        page.println("</ul></body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");
        String username = request.getParameter("username");

        if ("add-user".equals(action)) {
            phoneBook.addUser(username);
        } else if ("add-phone".equals(action)) {
            String phone = request.getParameter("phone");

            if (!phoneBook.add(username, phone.strip())) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Сначала добавьте пользователя");
                return;
            }
        }

        response.sendRedirect(request.getContextPath() + "/phone-book");
    }

}
