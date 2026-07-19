package controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.ArtemV2007.controller.UserController;
import io.github.ArtemV2007.dto.UserRequestDTO;
import io.github.ArtemV2007.dto.UserResponseDTO;
import io.github.ArtemV2007.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /api/users/{id} должен возвращать 200 OK, данные пользователя и HATEOAS-ссылки")
    void getUserById_ShouldReturnUserWithLinks() throws Exception {
        // Arrange
        Long userId = 1L;
        UserResponseDTO response = new UserResponseDTO(userId, "Иван", "ivan@mail.com", 25, LocalDateTime.now());
        Mockito.when(userService.getUserById(userId)).thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/api/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.name").value("Иван"))
                .andExpect(jsonPath("$.email").value("ivan@mail.com"))
                // Проверяем генерацию HATEOAS-ссылок для одиночного ресурса
                .andExpect(jsonPath("$._links.self.href").value("http://localhost/api/users/" + userId))
                .andExpect(jsonPath("$._links.update.href").value("http://localhost/api/users/" + userId))
                .andExpect(jsonPath("$._links.delete.href").value("http://localhost/api/users/" + userId))
                .andExpect(jsonPath("$._links.all-users.href").value("http://localhost/api/users"));
    }

    @Test
    @DisplayName("GET /api/users должен возвращать 200 OK и структуру CollectionModel с мета-ссылками")
    void getAllUsers_ShouldReturnCollectionModel() throws Exception {
        // Arrange
        Long userId = 2L;
        UserResponseDTO userResponse = new UserResponseDTO(userId, "Анна", "anna@mail.com", 30, LocalDateTime.now());
        Mockito.when(userService.getAllUsers()).thenReturn(List.of(userResponse));

        // Act & Assert
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                // ИСПРАВЛЕНО: HATEOAS оборачивает список в объект _embedded.userResponseDTOList
                .andExpect(jsonPath("$._embedded.userResponseDTOList[0].id").value(userId))
                .andExpect(jsonPath("$._embedded.userResponseDTOList[0].name").value("Анна"))
                .andExpect(jsonPath("$._embedded.userResponseDTOList[0]._links.self.href").value("http://localhost/api/users/" + userId))
                // Проверяем корневую ссылку самого списка (self)
                .andExpect(jsonPath("$._links.self.href").value("http://localhost/api/users"));
    }

    @Test
    @DisplayName("POST /api/users должен возвращать 201 Created при валидных данных и включать ссылки")
    void createUser_ShouldReturnCreatedWithLinks() throws Exception {
        // Arrange
        UserRequestDTO request = new UserRequestDTO("Анна", "anna@mail.com", 30);
        UserResponseDTO response = new UserResponseDTO(1L, "Анна", "anna@mail.com", 30, LocalDateTime.now());
        Mockito.when(userService.createUser(Mockito.any(UserRequestDTO.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Анна"))
                .andExpect(jsonPath("$._links.self.href").value("http://localhost/api/users/1"));
    }

    @Test
    @DisplayName("POST /api/users должен возвращать 400 Bad Request при невалидном email")
    void createUser_ShouldReturnBadRequest_WhenEmailIsInvalid() throws Exception {
        // Arrange
        UserRequestDTO invalidRequest = new UserRequestDTO("Анна", "invalid-email", -5);

        // Act & Assert
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("DELETE /api/users/{id} должен возвращать 204 No Content")
    void deleteUser_ShouldReturnNoContent() throws Exception {
        // Arrange
        Long userId = 1L;
        Mockito.doNothing().when(userService).deleteUser(userId);

        // Act & Assert
        mockMvc.perform(delete("/api/users/{id}", userId))
                .andExpect(status().isNoContent());
    }
}
