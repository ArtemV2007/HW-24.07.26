package io.github.ArtemV2007.dto;

import org.springframework.hateoas.RepresentationModel;
import java.time.LocalDateTime;

public class UserResponseDTO extends RepresentationModel<UserResponseDTO> {
    private Long id;
    private String name;
    private String email;
    private Integer age;
    private LocalDateTime createdAt;

    public UserResponseDTO(Long id, String name, String email, Integer age, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.age = age;
        this.createdAt = createdAt;
    }

    // Геттеры обязательны, чтобы Jackson мог преобразовать объект в JSON
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public Integer getAge() { return age; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
