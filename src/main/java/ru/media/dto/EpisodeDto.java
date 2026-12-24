package ru.media.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.io.Serializable;

public record EpisodeDto(
        @Schema(example = "1") @NotNull @Positive Integer number,
        @NotBlank @Size(max = 255) String title,
        @Schema(example = "https://example.com/episode.mp3")
        @NotBlank @Size(max = 2048) @URL(regexp = "https?://[^/\\s?#]+\\S*") String audioUrl,
        @Schema(description = "Длительность в секундах", example = "180")
        @NotNull @Positive Integer duration
) implements Serializable {}
