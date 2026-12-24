package ru.media.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.media.model.Article;

public interface ArticleRepository extends JpaRepository<Article, Long> {
}
