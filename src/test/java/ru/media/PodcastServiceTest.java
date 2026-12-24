package ru.media;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import ru.media.dto.EpisodeDto;
import ru.media.dto.PodcastRequest;
import ru.media.model.Podcast;
import ru.media.repository.PodcastRepository;
import ru.media.service.PodcastService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PodcastServiceTest {
    private final PodcastRepository repository = mock(PodcastRepository.class);
    private final PodcastService service = new PodcastService(repository);
    private final EpisodeDto first = new EpisodeDto(1, "Начало", "https://example.com/1.mp3", 60);
    private final EpisodeDto second = new EpisodeDto(2, "Гости", "https://example.com/2.mp3", 90);

    @Test
    void sortsEpisodesByNumber() {
        when(repository.save(any(Podcast.class))).thenAnswer(call -> call.getArgument(0));

        var result = service.create(new PodcastRequest("Эфир", List.of(second, first)));

        assertEquals(List.of(first, second), result.episodes());
    }

    @Test
    void rejectsDuplicateNumbers() {
        var request = new PodcastRequest("Эфир", List.of(first, first));

        var error = assertThrows(ResponseStatusException.class, () -> service.create(request));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verifyNoInteractions(repository);
    }

    @Test
    void cannotDeleteMissingPodcast() {
        var error = assertThrows(ResponseStatusException.class, () -> service.delete(10));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verify(repository, never()).delete(any());
    }
}
