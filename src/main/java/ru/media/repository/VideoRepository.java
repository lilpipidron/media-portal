package ru.media.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.media.model.Video;

public interface VideoRepository extends JpaRepository<Video, Long> {
}
