package ru.media.dto;

import java.io.Serializable;
import java.time.LocalDate;

public record ArticleResponse(Long id, String title, String text, String author, LocalDate publicationDate)
        implements Serializable {}
