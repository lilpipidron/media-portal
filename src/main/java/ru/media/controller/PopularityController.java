package ru.media.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.media.dto.PopularItem;
import ru.media.service.PopularityService;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class PopularityController {
    private final PopularityService popularity;

    @Operation(summary = "Топ-10 материалов за текущий час")
    @GetMapping("/api/popular")
    public List<PopularItem> top() {
        return popularity.top();
    }
}
