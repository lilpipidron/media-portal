package ru.media.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.media.dto.VideoRequest;
import ru.media.dto.VideoResponse;
import ru.media.service.VideoService;
import ru.media.service.PopularityService;

import java.util.List;

@Tag(name = "Видео")
@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
public class VideoController {
    private final VideoService service;
    private final PopularityService popularity;

    @Operation(summary = "Получить список")
    @GetMapping
    public List<VideoResponse> list() {
        return service.list();
    }

    @Operation(summary = "Получить видео по ID")
    @GetMapping("/{id}")
    public VideoResponse get(@PathVariable long id) {
        var video = service.get(id);
        popularity.view("videos", id);
        return video;
    }

    @Operation(summary = "Создать видео")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VideoResponse create(@Valid @RequestBody VideoRequest request) {
        return service.create(request);
    }

    @Operation(summary = "Обновить видео")
    @PutMapping("/{id}")
    public VideoResponse update(@PathVariable long id, @Valid @RequestBody VideoRequest request) {
        return service.update(id, request);
    }

    @Operation(summary = "Удалить видео")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
        popularity.remove("videos", id);
    }
}
