package ru.media.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.media.dto.PodcastRequest;
import ru.media.dto.PodcastResponse;
import ru.media.service.PodcastService;
import ru.media.service.PopularityService;

import java.util.List;

@Tag(name = "Подкасты")
@RestController
@RequestMapping("/api/podcasts")
@RequiredArgsConstructor
public class PodcastController {
    private final PodcastService service;
    private final PopularityService popularity;

    @Operation(summary = "Получить список")
    @GetMapping
    public List<PodcastResponse> list() {
        return service.list();
    }

    @Operation(summary = "Получить подкаст по ID")
    @GetMapping("/{id}")
    public PodcastResponse get(@PathVariable long id) {
        var podcast = service.get(id);
        popularity.view("podcasts", id);
        return podcast;
    }

    @Operation(summary = "Создать подкаст")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PodcastResponse create(@Valid @RequestBody PodcastRequest request) {
        return service.create(request);
    }

    @Operation(summary = "Обновить подкаст и список эпизодов")
    @PutMapping("/{id}")
    public PodcastResponse update(@PathVariable long id, @Valid @RequestBody PodcastRequest request) {
        return service.update(id, request);
    }

    @Operation(summary = "Удалить подкаст")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
        popularity.remove("podcasts", id);
    }
}
