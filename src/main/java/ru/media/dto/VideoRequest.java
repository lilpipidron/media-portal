package ru.media.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

public record VideoRequest(
        @NotBlank @Size(max = 255) String title,
        @Schema(example = "https://example.com/video.mp4")
        @NotBlank @Size(max = 2048) @URL(regexp = "https?://[^/\\s?#]+\\S*") String url,
        @Schema(description = "Длительность в секундах", example = "180")
        @NotNull @Positive Integer duration
) {}
