package ru.media.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.media.dto.ArticleRequest;
import ru.media.dto.ArticleResponse;
import ru.media.service.ArticleService;
import ru.media.service.PopularityService;

import java.util.List;

@Tag(name = "Статьи")
@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {
    private final ArticleService service;
    private final PopularityService popularity;

    @Operation(summary = "Получить список")
    @GetMapping
    public List<ArticleResponse> list() {
        return service.list();
    }

    @Operation(summary = "Получить статью по ID")
    @GetMapping("/{id}")
    public ArticleResponse get(@PathVariable long id) {
        var article = service.get(id);
        popularity.view("articles", id);
        return article;
    }

    @Operation(summary = "Создать статью")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ArticleResponse create(@Valid @RequestBody ArticleRequest request) {
        return service.create(request);
    }

    @Operation(summary = "Обновить статью")
    @PutMapping("/{id}")
    public ArticleResponse update(@PathVariable long id, @Valid @RequestBody ArticleRequest request) {
        return service.update(id, request);
    }

    @Operation(summary = "Удалить статью")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
        popularity.remove("articles", id);
    }
}
