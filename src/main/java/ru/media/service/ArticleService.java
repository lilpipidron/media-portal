package ru.media.service;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.media.dto.ArticleRequest;
import ru.media.dto.ArticleResponse;
import ru.media.model.Article;
import ru.media.repository.ArticleRepository;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ArticleService {
    private final ArticleRepository repository;

    public List<ArticleResponse> list() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Cacheable("articles")
    public ArticleResponse get(long id) {
        return toResponse(find(id));
    }

    public ArticleResponse create(ArticleRequest request) {
        var article = new Article();
        fill(article, request);
        return toResponse(repository.save(article));
    }

    @CacheEvict(value = "articles", key = "#id")
    public ArticleResponse update(long id, ArticleRequest request) {
        var article = find(id);
        fill(article, request);
        return toResponse(article);
    }

    @CacheEvict("articles")
    public void delete(long id) {
        repository.delete(find(id));
    }

    private Article find(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Статья не найдена"));
    }

    private void fill(Article article, ArticleRequest request) {
        article.setTitle(request.title());
        article.setText(request.text());
        article.setAuthor(request.author());
        article.setPublicationDate(request.publicationDate());
    }

    private ArticleResponse toResponse(Article article) {
        return new ArticleResponse(article.getId(), article.getTitle(), article.getText(),
                article.getAuthor(), article.getPublicationDate());
    }
}
