package io.github.ArtemV2007.controller;

import io.github.ArtemV2007.dto.UserRequestDTO;
import io.github.ArtemV2007.dto.UserResponseDTO;
import io.github.ArtemV2007.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.Link;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Управление пользователями", description = "CRUD API пользователей с поддержкой HATEOAS и уведомлений")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @Operation(summary = "Создать нового пользователя", description = "Сохраняет пользователя в PostgreSQL и отправляет событие CREATE в Kafka")
    @ApiResponse(responseCode = "201", description = "Пользователь успешно создан")
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserRequestDTO dto) {
        UserResponseDTO response = userService.createUser(dto);
        addHateoasLinks(response);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить пользователя по ID", description = "Возвращает профиль пользователя вместе со связанными HATEOAS ссылками")
    @ApiResponse(responseCode = "200", description = "Пользователь успешно найден")
    @ApiResponse(responseCode = "404", description = "Пользователь с указанным ID не существует")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable Long id) {
        UserResponseDTO response = userService.getUserById(id);
        addHateoasLinks(response);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Получить список всех пользователей", description = "Возвращает массив пользователей, где каждый объект снабжен собственными навигационными ссылками")
    public ResponseEntity<CollectionModel<UserResponseDTO>> getAllUsers() {
        List<UserResponseDTO> users = userService.getAllUsers();

        // Каждому элементу списка генерируем индивидуальные ссылки (просмотр, обновление, удаление)
        users.forEach(this::addHateoasLinks);

        // Для списков HATEOAS использует CollectionModel. Добавляем ссылку на "самого себя" (весь список)
        Link selfLink = linkTo(methodOn(UserController.class).getAllUsers()).withSelfRel();
        CollectionModel<UserResponseDTO> result = CollectionModel.of(users, selfLink);

        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить существующего пользователя", description = "Модифицирует поля пользователя по его ID")
    @ApiResponse(responseCode = "200", description = "Данные успешно обновлены")
    @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    public ResponseEntity<UserResponseDTO> updateUser(@PathVariable Long id, @Valid @RequestBody UserRequestDTO dto) {
        UserResponseDTO response = userService.updateUser(id, dto);
        addHateoasLinks(response);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить пользователя", description = "Стирает запись из БД и инициирует отправку события DELETE в Kafka для оповещения по email")
    @ApiResponse(responseCode = "244", description = "Пользователь успешно удален")
    @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    // Вспомогательный метод автоматической сборки навигационных линков
    private void addHateoasLinks(UserResponseDTO dto) {
        // Ссылка на детальный просмотр этого юзера: GET /api/users/{id}
        dto.add(linkTo(methodOn(UserController.class).getUserById(dto.getId())).withSelfRel());

        // Ссылка на операцию редактирования: PUT /api/users/{id}
        dto.add(linkTo(methodOn(UserController.class).updateUser(dto.getId(), null)).withRel("update"));

        // Ссылка на операцию удаления: DELETE /api/users/{id}
        dto.add(linkTo(methodOn(UserController.class).deleteUser(dto.getId())).withRel("delete"));

        // Ссылка на возврат к полному списку: GET /api/users
        dto.add(linkTo(methodOn(UserController.class).getAllUsers()).withRel("all-users"));
    }
}
