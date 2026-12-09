import java.util.ArrayList;
import java.util.HashMap;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Scanner;
import java.io.BufferedWriter;
import java.io.FileWriter;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.http.HttpSession;

@WebServlet(value = "/phone-book", loadOnStartup = 1)
public class BoardServlet extends HttpServlet {

    private final HashMap<String, String> credantials = new HashMap<>();
    private final ArrayList<Announcement> announcements = new ArrayList<>();
    private int nextAnnouncementId = 1;

    @Override
    public void init() throws ServletException {
        String path = getServletContext().getRealPath("/WEB-INF/users.txt");
        try {
            load(path);
        } catch (IOException e) {
            throw new ServletException("Не удалось загрузить пользователей", e);
        }
    }

    public synchronized void load(String fileName) throws IOException {
        try (Scanner scanner = new Scanner(
                new File(fileName), StandardCharsets.UTF_8)) {
            credantials.clear();

            while (scanner.hasNextLine()) {
                String[] parts = scanner.nextLine().trim().split("\\s+", 2);

                credantials.put(parts[0], parts[1]);
            }
        }
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");

        if ("add-announcement".equals(request.getParameter("action"))) {
            addAnnouncement(request, response);
            return;
        }

        if ("delete-announcement".equals(request.getParameter("action"))) {
            deleteAnnouncement(request, response);
            return;
        }

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        String userPasswordDict = credantials.get(username);
        if (userPasswordDict != null && userPasswordDict.equals(password)) {
            HttpSession session = request.getSession();
            session.setAttribute("username", username);
            response.sendRedirect(request.getContextPath() + "/phone-book");
        } else {
            response.sendRedirect(request.getContextPath() + "/phone-book?page=login&error=1");
        }
    }

    private void addAnnouncement(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        String username;
        if (session == null) {
            username = null;
        } else {
            username = (String) session.getAttribute("username");
        }
        if (username == null) {
            response.sendRedirect(request.getContextPath() + "/phone-book?page=login");
            return;
        }

        String text = request.getParameter("text");
        if (text == null || text.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Введите текст объявления");
            return;
        }

        synchronized (announcements) {
            announcements.add(new Announcement(username, LocalDateTime.now().withNano(0), text, nextAnnouncementId++));
        }
        response.sendRedirect(request.getContextPath() + "/phone-book");
    }

    private void deleteAnnouncement(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        String username = null;
        if (session != null) {
            username = (String) session.getAttribute("username");
        }
        if (username == null) {
            response.sendRedirect(request.getContextPath() + "/phone-book?page=login");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Некорректный номер объявления");
            return;
        }

        boolean deleted = false;
        synchronized (announcements) {
            for (int i = 0; i < announcements.size(); i++) {
                Announcement announcement = announcements.get(i);
                if (announcement.getId() == id && username.equals(announcement.getUsername())) {
                    announcements.remove(i);
                    deleted = true;
                    break;
                }
            }
        }

        if (deleted) {
            response.sendRedirect(request.getContextPath() + "/phone-book");
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Объявление недоступно для удаления");
        }
    }

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        String page = request.getParameter("page");

        if ("login".equals(page)) {
            response.setContentType("text/html;charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.println("""
                    <!doctype html>
                    <html lang="ru">
                    <head>
                        <meta charset="UTF-8">
                        <title>Вход в систему</title>
                        <link rel="stylesheet" href="style.css">
                    </head>
                    <body>
                        <h1>Вход в систему</h1>
                    """);
            if ("1".equals(request.getParameter("error"))) {
                out.println("<p>Неверный логин или пароль.</p>");
            }
            request.getRequestDispatcher("/WEB-INF/login.html").include(request, response);
            out.println("</body></html>");
            return;
        }

        if ("logout".equals(page)) {
            HttpSession currentSession = request.getSession(false);
            if (currentSession != null) {
                currentSession.invalidate();
            }

            response.sendRedirect(request.getContextPath() + "/phone-book");
            return;
        }

        HttpSession session = request.getSession(false);
        boolean loggerId = session != null && session.getAttribute("username") != null;
        if ("add-announcement".equals(page)) {
            if (loggerId) {
                request.getRequestDispatcher("/WEB-INF/add-announcement.html").forward(request, response);
            } else {
                response.sendRedirect(request.getContextPath() + "/phone-book?page=login");
            }
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        out.println("""
                <!doctype html>
                <html lang="ru">
                <head>
                    <meta charset="UTF-8">
                    <title>Доска объявлений</title>
                    <link rel="stylesheet" href="style.css">
                </head>
                <body>
                    <h1>Доска объявлений</h1>
                """);

        if (loggerId) {
            out.println("""
                        <a class="command-link" href="phone-book?page=add-announcement">Добавить объявление</a>
                        <a class="command-link" href="phone-book?page=logout">Выйти из системы</a>
                    """);
        } else {
            out.println("""
                        <a class="command-link" href="phone-book?page=login">Войти в систему</a>
                    """);
        }

        ArrayList<Announcement> announcementsToShow;
        synchronized (announcements) {
            announcementsToShow = new ArrayList<>(announcements);
        }

        for (Announcement announcement : announcementsToShow) {
            String heading = announcement.getCreatedAt() + " — " + announcement.getUsername();
            out.println("<h2 class=\"announcement-heading\">" + heading + "</h2>");
            out.println("<p class=\"announcement-text\">" + announcement.getText() + "</p>");
            if (loggerId && announcement.getUsername().equals(session.getAttribute("username"))) {

                out.println("""
                        <form action="phone-book" method="post">
                            <input type="hidden" name="action" value="delete-announcement">
                        """);
                out.println("<input type=\"hidden\" name=\"id\" value=\"" + announcement.getId() + "\">");
                out.println("""
                            <button type="submit">Удалить</button>
                        </form>
                        """);
            }
        }
        out.println("</body></html>");
    }
}
