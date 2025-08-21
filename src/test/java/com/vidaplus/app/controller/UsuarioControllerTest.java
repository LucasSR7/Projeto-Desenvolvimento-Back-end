package com.vidaplus.app.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vidaplus.app.model.Usuario;
import com.vidaplus.app.service.LogAuditoriaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test") // usa application-test.yml
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private LogAuditoriaService logService; // mocka serviço de log

    @Test
    void deveCriarUsuarioComSucesso() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setEmail("teste@teste.com");
        usuario.setSenhaHash("123456");
        usuario.setTipo(Usuario.TipoUsuario.PROFISSIONAL);
        usuario.setAtivo(true);

        mockMvc.perform(post("/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(usuario)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.email").value("teste@teste.com"))
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    void naoDeveCriarUsuarioSemEmail() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setSenhaHash("123456");
        usuario.setTipo(Usuario.TipoUsuario.PROFISSIONAL);

        mockMvc.perform(post("/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(usuario)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Email é obrigatório"));
    }

    @Test
    void naoDeveCriarUsuarioComEmailDuplicado() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setEmail("duplicado@teste.com");
        usuario.setSenhaHash("123456");
        usuario.setTipo(Usuario.TipoUsuario.PACIENTE);
        usuario.setAtivo(true);

        // cria primeiro usuário
        mockMvc.perform(post("/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(usuario)))
                .andExpect(status().isCreated());

        // tenta criar usuário com mesmo email
        mockMvc.perform(post("/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(usuario)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Email já cadastrado"));
    }
}
