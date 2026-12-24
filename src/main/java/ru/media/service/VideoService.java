package ru.media.service;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.media.dto.VideoRequest;
import ru.media.dto.VideoResponse;
import ru.media.model.Video;
import ru.media.repository.VideoRepository;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class VideoService {
    private final VideoRepository repository;

    public List<VideoResponse> list() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Cacheable("videos")
    public VideoResponse get(long id) {
        return toResponse(find(id));
    }

    public VideoResponse create(VideoRequest request) {
        var video = new Video();
        fill(video, request);
        return toResponse(repository.save(video));
    }

    @CacheEvict(value = "videos", key = "#id")
    public VideoResponse update(long id, VideoRequest request) {
        var video = find(id);
        fill(video, request);
        return toResponse(video);
    }

    @CacheEvict("videos")
    public void delete(long id) {
        repository.delete(find(id));
    }

    private Video find(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Видео не найдено"));
    }

    private void fill(Video video, VideoRequest request) {
        video.setTitle(request.title());
        video.setUrl(request.url());
        video.setDuration(request.duration());
    }

    private VideoResponse toResponse(Video video) {
        return new VideoResponse(video.getId(), video.getTitle(), video.getUrl(), video.getDuration());
    }
}
