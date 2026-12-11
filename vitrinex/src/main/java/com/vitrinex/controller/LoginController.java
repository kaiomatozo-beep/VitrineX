package com.vitrinex.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.vitrinex.model.Usuario;
import com.vitrinex.repository.UsuarioRepository;

@Controller
public class LoginController {

    private final UsuarioRepository usuarioRepository;

    public LoginController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/")
    public String raiz() {
        return "redirect:/inicio";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/inicio")
    public String inicio(Authentication authentication, Model model) {
        String email = authentication.getName();
        String nome = usuarioRepository.findByEmailIgnoreCase(email)
                .map(Usuario::getNome)
                .orElse(email);
        model.addAttribute("nome", nome);
        model.addAttribute("email", email);
        return "inicio";
    }
}
