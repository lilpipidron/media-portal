package ru.media;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.media.service.PopularityService;

import java.util.stream.Stream;

import static org.mockito.Mockito.verify;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ContentApiTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @MockitoBean
    private PopularityService popularity;

    static Stream<Arguments> contentExamples() {
        return Stream.of(
                Arguments.of("articles", """
                        {"title":"Кино","text":"Новости","author":"Анна","publicationDate":"2026-01-10"}
                        """, """
                        {"title":"Театр","text":"Афиша","author":"Иван","publicationDate":"2026-01-11"}
                        """),
                Arguments.of("videos", """
                        {"title":"Трейлер","url":"https://example.com/1.mp4","duration":60}
                        """, """
                        {"title":"Фильм","url":"https://example.com/2.mp4","duration":3600}
                        """),
                Arguments.of("podcasts", """
                        {"title":"Эфир","episodes":[
                            {"number":1,"title":"Вводная","audioUrl":"https://example.com/1.mp3","duration":50},
                            {"number":2,"title":"Гости","audioUrl":"https://example.com/2.mp3","duration":80}]}
                        """, """
                        {"title":"Интервью","episodes":[
                            {"number":1,"title":"Гость","audioUrl":"https://example.com/3.mp3","duration":90}]}
                        """)
        );
    }

    @ParameterizedTest
    @MethodSource("contentExamples")
    void crud(String type, String body, String updated) throws Exception {
        String path = "/api/" + type;
        var response = mvc.perform(post(path).contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(content().json(body))
                .andReturn().getResponse();
        long id = mapper.readTree(response.getContentAsByteArray()).get("id").asLong();
        String item = path + "/" + id;

        mvc.perform(get(path)).andExpect(status().isOk()).andExpect(content().json("[" + body + "]"));
        mvc.perform(get(item)).andExpect(status().isOk()).andExpect(content().json(body));
        verify(popularity).view(type, id);

        mvc.perform(put(item).contentType(APPLICATION_JSON).content(updated))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(content().json(updated));
        mvc.perform(get(item)).andExpect(status().isOk()).andExpect(content().json(updated));

        mvc.perform(delete(item)).andExpect(status().isNoContent());
        verify(popularity).remove(type, id);
        mvc.perform(get(item)).andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
        mvc.perform(put(item).contentType(APPLICATION_JSON).content(body)).andExpect(status().isNotFound());
        mvc.perform(delete(item)).andExpect(status().isNotFound());
    }

    static Stream<Arguments> invalidRequests() {
        return Stream.of(
                Arguments.of("articles", """
                        {"title":" ","text":"Текст","author":"Анна"}
                        """),
                Arguments.of("videos", """
                        {"title":"Фильм","url":"bad","duration":60}
                        """),
                Arguments.of("videos", """
                        {"title":"Фильм","url":"https://example.com/a.mp4","duration":0}
                        """),
                Arguments.of("podcasts", """
                        {"title":"Эфир","episodes":[{"number":0,"title":"Гости","audioUrl":"bad","duration":-1}]}
                        """),
                Arguments.of("podcasts", """
                        {"title":"Эфир","episodes":[null]}
                        """)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidRequests")
    void rejectsInvalidData(String type, String body) throws Exception {
        mvc.perform(post("/api/" + type).contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").isNotEmpty());
    }

    @Test
    void keepsOldEpisodesWhenUpdateFails() throws Exception {
        String episode = """
                {"number":1,"title":"Пилот","audioUrl":"https://example.com/a.mp3","duration":60}
                """;
        String body = """
                {"title":"Сезон","episodes":[%s]}
                """;
        var response = mvc.perform(post("/api/podcasts").contentType(APPLICATION_JSON).content(body.formatted(episode)))
                .andExpect(status().isCreated())
                .andReturn().getResponse();
        String path = "/api/podcasts/" + mapper.readTree(response.getContentAsByteArray()).get("id").asLong();

        mvc.perform(put(path).contentType(APPLICATION_JSON).content(body.formatted(episode + "," + episode)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
        mvc.perform(get(path)).andExpect(status().isOk()).andExpect(content().json(body.formatted(episode)));
        mvc.perform(delete(path)).andExpect(status().isNoContent());
    }

    @Test
    void rejectsBrokenJson() throws Exception {
        mvc.perform(post("/api/videos").contentType(APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").isString());
    }
}
