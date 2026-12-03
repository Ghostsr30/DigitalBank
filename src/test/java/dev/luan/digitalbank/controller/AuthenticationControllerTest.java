package dev.luan.digitalbank.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.luan.digitalbank.DTO.userDTO.AuthenticationDTO;
import dev.luan.digitalbank.DTO.userDTO.RegisterDTO;
import dev.luan.digitalbank.domain.UserRole;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class AuthenticationControllerTest{

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void registerUserSuccessfully() throws Exception {
        RegisterDTO dto = new RegisterDTO("luan@gmail.com", "1234", UserRole.USER);

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    @Test
    void badRequestRegisterDuplicateLogin() throws Exception {
        RegisterDTO dto = new RegisterDTO("duplicate@gmail.com",  "1234", UserRole.USER);
        String json = mapper.writeValueAsString(dto);

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk());

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginReturnJwtToken()  throws Exception {
        RegisterDTO dto = new RegisterDTO("luan@gmail.com", "1234", UserRole.USER);

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(dto)));

        AuthenticationDTO login = new AuthenticationDTO("luan@gmail.com", "1234");

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void blockedToken() throws Exception {
        mockMvc.perform(get("/accounts/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    void userFromBlockingAccount() throws Exception {
        RegisterDTO dto = new RegisterDTO("luan@gmail.com", "1234", UserRole.USER);

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(dto)));

        AuthenticationDTO login = new AuthenticationDTO("luan@gmail.com", "1234");
        MvcResult result = mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(login)))
                .andReturn();

        String json = result.getResponse().getContentAsString();
        String token = mapper.readTree(json).get("token").asText();

        mockMvc.perform(patch("/accounts/1/block")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }
}
