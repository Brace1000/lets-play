package com.letsplay.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
public record ProductDto(
    String id, 
    @NotBlank String name, 
    @NotBlank String description, 
    @NotNull @Positive Double price, 
    String userId) {}
