package cl.duocuc.cimuc.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "demo"})
class BackendApiIntegrationTest {

    @Autowired MockMvc mvc;

    @Test
    void registroLoginBasicoYPerfilProtegidoFuncionan() throws Exception {
        String email = email();
        String password = "ClaveDemo123";
        register(email, password);

        mvc.perform(get("/api/auth/me").with(httpBasic(email, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        mvc.perform(get("/api/auth/me").with(httpBasic(email, "incorrecta")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void cuentaDemoDeAccesoRapidoEstaDisponibleEnPerfilDemo() throws Exception {
        mvc.perform(get("/api/auth/me").with(httpBasic("demo@example.test", "ClaveDemo123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Usuario Demo"))
                .andExpect(jsonPath("$.email").value("demo@example.test"));
    }

    @Test
    void entradasInvalidasYCorreoDuplicadoDevuelvenErroresControlados() throws Exception {
        String email = email();
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Usuario\",\"email\":\"" + email
                                + "\",\"password\":\"corta\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.password").exists());

        register(email, "ClaveDemo123");
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Usuario\",\"email\":\"" + email
                                + "\",\"password\":\"ClaveDemo123\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void recuperacionSimuladaPermiteRestablecerLaContrasena() throws Exception {
        String email = email();
        register(email, "ClaveDemo123");
        String response = mvc.perform(post("/api/auth/recovery/request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String code = response.replaceFirst("(?s).*?\"demoCode\"\\s*:\\s*\"(\\d{6})\".*", "$1");

        mvc.perform(post("/api/auth/recovery/confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"code\":\"" + code
                                + "\",\"newPassword\":\"ClaveNueva123\"}"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/me").with(httpBasic(email, "ClaveNueva123")))
                .andExpect(status().isOk());
    }

    @Test
    void usuarioPuedeHacerCrudSoloDeSusSolicitudes() throws Exception {
        String ownerEmail = email();
        String ownerPassword = "ClaveDemo123";
        String otherEmail = email();
        String otherPassword = "ClaveDemo123";
        register(ownerEmail, ownerPassword);
        register(otherEmail, otherPassword);

        String body = """
                {"projectId":1,"contactName":"Usuario Demo","contactEmail":"demo@example.test",
                 "organization":"Organización ficticia","reason":"Colaboración","message":"Mensaje de prueba"}
                """;
        String response = mvc.perform(post("/api/contact-requests")
                        .with(httpBasic(ownerEmail, ownerPassword))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectTitle").value("Edificio Experimental de 6 Pisos en CLT"))
                .andReturn().getResponse().getContentAsString();
        long id = Long.parseLong(response.replaceFirst("(?s).*?\"id\"\\s*:\\s*(\\d+).*", "$1"));

        mvc.perform(get("/api/contact-requests").with(httpBasic(ownerEmail, ownerPassword)))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(get("/api/contact-requests/{id}", id).with(httpBasic(otherEmail, otherPassword)))
                .andExpect(status().isNotFound());

        String updatedBody = """
                {"projectId":2,"contactName":"Usuario Demo Editado","contactEmail":"demo@example.test",
                 "organization":"Organización ficticia","reason":"Consulta","message":"Mensaje actualizado"}
                """;
        mvc.perform(put("/api/contact-requests/{id}", id)
                        .with(httpBasic(ownerEmail, ownerPassword))
                        .contentType(MediaType.APPLICATION_JSON).content(updatedBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contactName").value("Usuario Demo Editado"))
                .andExpect(jsonPath("$.projectId").value(2));

        mvc.perform(delete("/api/contact-requests/{id}", id).with(httpBasic(ownerEmail, ownerPassword)))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/contact-requests").with(httpBasic(ownerEmail, ownerPassword)))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void catalogoDeProyectosEsPublicoYFiltrable() throws Exception {
        mvc.perform(get("/api/projects").param("areaId", "1").param("year", "2025"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Edificio Experimental de 6 Pisos en CLT"));

        mvc.perform(get("/api/projects/{id}", 9999))
                .andExpect(status().isNotFound());
    }

    private void register(String email, String password) throws Exception {
        String body = """
                {"name":"Usuario de Prueba","email":"%s","password":"%s"}
                """.formatted(email, password);
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
    }

    private String email() {
        return "demo-" + UUID.randomUUID() + "@example.test";
    }
}
