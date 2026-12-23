package com.habibahdev.docsia.conversation.dto.message;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MessageRequest(
    @NotBlank(message = "La question est obligatoire")
        @Size(max = 1000, message = "La question ne doit pas dépasser 1000 caractères")
        String content) {}
