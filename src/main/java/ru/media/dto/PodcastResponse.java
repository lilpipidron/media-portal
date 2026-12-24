package ru.media.dto;

import java.io.Serializable;
import java.util.List;

public record PodcastResponse(Long id, String title, List<EpisodeDto> episodes)
        implements Serializable {}
