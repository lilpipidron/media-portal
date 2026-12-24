package ru.media.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.media.model.Podcast;

public interface PodcastRepository extends JpaRepository<Podcast, Long> {
}
