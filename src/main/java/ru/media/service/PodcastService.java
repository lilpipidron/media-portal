package ru.media.service;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.media.dto.EpisodeDto;
import ru.media.dto.PodcastRequest;
import ru.media.dto.PodcastResponse;
import ru.media.model.Episode;
import ru.media.model.Podcast;
import ru.media.repository.PodcastRepository;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class PodcastService {
    private final PodcastRepository repository;

    public List<PodcastResponse> list() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Cacheable("podcasts")
    public PodcastResponse get(long id) {
        return toResponse(find(id));
    }

    public PodcastResponse create(PodcastRequest request) {
        var podcast = new Podcast();
        fill(podcast, request);
        return toResponse(repository.save(podcast));
    }

    @CacheEvict(value = "podcasts", key = "#id")
    public PodcastResponse update(long id, PodcastRequest request) {
        var podcast = find(id);
        podcast.getEpisodes().clear();
        repository.flush();
        fill(podcast, request);
        return toResponse(podcast);
    }

    @CacheEvict("podcasts")
    public void delete(long id) {
        repository.delete(find(id));
    }

    private Podcast find(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Подкаст не найден"));
    }

    private void fill(Podcast podcast, PodcastRequest request) {
        podcast.setTitle(request.title());
        var numbers = new HashSet<Integer>();
        for (var dto : request.episodes()) {
            if (!numbers.add(dto.number())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Номера эпизодов должны быть уникальны");
            }
            var episode = new Episode();
            episode.setPodcast(podcast);
            episode.setNumber(dto.number());
            episode.setTitle(dto.title());
            episode.setAudioUrl(dto.audioUrl());
            episode.setDuration(dto.duration());
            podcast.getEpisodes().add(episode);
        }
        podcast.getEpisodes().sort(Comparator.comparingInt(Episode::getNumber));
    }

    private PodcastResponse toResponse(Podcast podcast) {
        var episodes = podcast.getEpisodes().stream()
                .map(e -> new EpisodeDto(e.getNumber(), e.getTitle(), e.getAudioUrl(), e.getDuration()))
                .toList();
        return new PodcastResponse(podcast.getId(), podcast.getTitle(), episodes);
    }
}
