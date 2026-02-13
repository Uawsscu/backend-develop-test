package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({UserController.class, HealthCheckController.class})
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void getAllUsers_ShouldReturnList() throws Exception {
        User user1 = new User();
        user1.setId(1L);
        user1.setName("John Doe");
        user1.setUsername("johndoe");
        user1.setEmail("john@example.com");
        when(userService.getAllUsers()).thenReturn(Arrays.asList(user1));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("John Doe"));
    }

    @Test
    public void getUserById_Success() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setName("John Doe");
        when(userService.getUserById(1L)).thenReturn(user);

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Doe"));
    }

    @Test
    public void getUserById_NotFound() throws Exception {
        when(userService.getUserById(99L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND"));

        mockMvc.perform(get("/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("USER_NOT_FOUND"));
    }

    @Test
    public void getUserById_TypeMismatch() throws Exception {
        mockMvc.perform(get("/users/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("userId must be a number"));
    }

    @Test
    public void createUser_Success() throws Exception {
        User user = new User();
        user.setName("Jane Doe");
        user.setUsername("janedoe");
        user.setEmail("jane@example.com");

        User createdUser = new User();
        createdUser.setId(1L);
        createdUser.setName("Jane Doe");
        createdUser.setUsername("janedoe");
        createdUser.setEmail("jane@example.com");
        
        when(userService.createUser(any(User.class))).thenReturn(createdUser);

        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Jane Doe"));
    }

    @Test
    public void createUser_ValidationError() throws Exception {
        User invalidUser = new User();
        invalidUser.setName("");

        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidUser)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad Request"));
    }

    @Test
    public void createUser_DuplicateUsername() throws Exception {
        User user = new User();
        user.setName("Jane Doe");
        user.setUsername("janedoe");
        user.setEmail("jane@example.com");

        when(userService.createUser(any(User.class))).thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "USER_IS_EXIST"));

        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("USER_IS_EXIST"));
    }

    @Test
    public void updateUser_Success() throws Exception {
        User user = new User();
        user.setName("Updated Name");
        user.setUsername("updated");
        user.setEmail("updated@example.com");

        when(userService.updateUser(anyLong(), any(User.class))).thenReturn(user);

        mockMvc.perform(put("/users/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Name"));
    }

    @Test
    public void deleteUser_Success() throws Exception {
        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    public void deleteUser_NotFound() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND")).when(userService).deleteUser(99L);

        mockMvc.perform(delete("/users/99"))
                .andExpect(status().isNotFound());
    }

}
