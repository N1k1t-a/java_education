package guap.articlecatalog.controller;

import guap.articlecatalog.service.UserService;
import guap.articlecatalog.service.UserService.RegistrationResult;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RegistrationController {
    private final UserService userService;

    public RegistrationController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String showForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam("login") String login,
                           @RequestParam("password") String password,
                           Model model) {
        RegistrationResult result = userService.register(login, password);
        switch (result) {
            case CREATED -> {
                return "redirect:/login";
            }
            case INVALID_LOGIN -> model.addAttribute("error", "Укажи логин длиной до 150 символов");
            case INVALID_PASSWORD -> model.addAttribute("error", "Укажи пароль длиной до 300 символов");
            case LOGIN_TAKEN -> model.addAttribute("error", "Этот логин уже занят");
        }
        return "register";
    }
}
