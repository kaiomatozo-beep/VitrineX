package com.vitrinex;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.vitrinex.config.SecurityConfig;
import com.vitrinex.controller.LoginController;
import com.vitrinex.model.Usuario;
import com.vitrinex.repository.UsuarioRepository;
import com.vitrinex.service.UsuarioDetailsService;

/**
 * Testes de segurança sem MySQL: o repositório é simulado (mock) e o restante
 * (Spring Security, BCrypt, UserDetailsService, Thymeleaf) é real.
 */
@WebMvcTest(LoginController.class)
@Import({ SecurityConfig.class, UsuarioDetailsService.class })
class LoginSegurancaTest {

    private static final String EMAIL = "usuario@vitrinex.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockBean
    private UsuarioRepository usuarioRepository;

    private void cadastrarUsuario(boolean ativo) {
        Usuario usuario = new Usuario("Usuário VitrineX", EMAIL, passwordEncoder.encode("123456"), ativo);
        when(usuarioRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(usuario));
    }

    @Test
    void acessoAnonimoAInicioRedirecionaParaLogin() throws Exception {
        mockMvc.perform(get("/inicio"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }

    @Test
    void paginaDeLoginEhPublica() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Acesse sua conta")));
    }

    @Test
    void emailInexistenteRedirecionaParaLoginComErro() throws Exception {
        when(usuarioRepository.findByEmailIgnoreCase(anyString())).thenReturn(Optional.empty());

        mockMvc.perform(formLogin("/login").user("email", "naoexiste@vitrinex.com").password("senha", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?erro=true"))
                .andExpect(unauthenticated());
    }

    @Test
    void senhaIncorretaRedirecionaParaLoginComErro() throws Exception {
        cadastrarUsuario(true);

        mockMvc.perform(formLogin("/login").user("email", EMAIL).password("senha", "senhaErrada"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?erro=true"))
                .andExpect(unauthenticated());
    }

    @Test
    void credenciaisValidasAutenticamERedirecionamParaInicio() throws Exception {
        cadastrarUsuario(true);

        mockMvc.perform(formLogin("/login").user("email", EMAIL).password("senha", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/inicio"))
                .andExpect(authenticated().withUsername(EMAIL));
    }

    @Test
    void usuarioInativoNaoConsegueEntrar() throws Exception {
        cadastrarUsuario(false);

        mockMvc.perform(formLogin("/login").user("email", EMAIL).password("senha", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?erro=true"))
                .andExpect(unauthenticated());
    }

    @Test
    void camposVaziosNaoSaoAutenticados() throws Exception {
        mockMvc.perform(formLogin("/login").user("email", "").password("senha", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?vazio=true"))
                .andExpect(unauthenticated());

        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void emailComFormatoInvalidoNaoEhAutenticado() throws Exception {
        mockMvc.perform(formLogin("/login").user("email", "isto-nao-e-email").password("senha", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?emailInvalido=true"))
                .andExpect(unauthenticated());

        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void usuarioAutenticadoVeAPaginaInicial() throws Exception {
        mockMvc.perform(get("/inicio").with(user(EMAIL)))
                .andExpect(status().isOk())
                .andExpect(view().name("inicio"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Login realizado com sucesso")));
    }

    @Test
    void logoutRedirecionaParaLoginComMensagem() throws Exception {
        mockMvc.perform(post("/logout").with(user(EMAIL)).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout=true"));
    }
}
