package com.ensa.bingo.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PlayerRegisterRequest {
    @NotBlank(message = "Le nom est obligatoire")
    private String name;
    @Email(message = "Email invalide")
    @NotBlank(message = "L'email est obligatoire")
    private String email;
}
