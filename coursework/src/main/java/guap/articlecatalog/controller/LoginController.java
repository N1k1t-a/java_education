package guap.articlecatalog.controller;

import guap.articlecatalog.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
public class LoginController {
    private final UserService userService;

    public LoginController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam("login") String login,
            @RequestParam("password") String password,
            HttpServletRequest request,
            Model model) {
        Optional<Long> userId = userService.authenticate(login, password);

        if (userId.isEmpty()) {
            model.addAttribute("error", "Неверный логин или пароль");
            return "login";
        }
        HttpSession session = request.getSession();
        request.changeSessionId();
        session.setAttribute("userId", userId.get());

        return "redirect:/articles";
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/login";
    }
}
