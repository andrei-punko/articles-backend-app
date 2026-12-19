package by.andd3dfx.services.impl;

import by.andd3dfx.annotations.CustomLog;
import by.andd3dfx.dto.ArticleDto;
import by.andd3dfx.dto.ArticleUpdateDto;
import by.andd3dfx.exceptions.ArticleNotFoundException;
import by.andd3dfx.exceptions.AuthorNotFoundException;
import by.andd3dfx.mappers.ArticleMapper;
import by.andd3dfx.persistence.dao.ArticleRepository;
import by.andd3dfx.persistence.dao.AuthorRepository;
import by.andd3dfx.persistence.entities.Article;
import by.andd3dfx.persistence.entities.Author;
import by.andd3dfx.services.IArticleService;
import java.time.Clock;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArticleService implements IArticleService {

    private final ArticleRepository articleRepository;
    private final AuthorRepository authorRepository;
    private final ArticleMapper articleMapper;
    private final Clock clock;

    @CustomLog
    @Transactional
    @Override
    public ArticleDto create(ArticleDto articleDto) {
        Long authorId = articleDto.getAuthor().getId();
        Author author = authorRepository.findById(authorId)
            .orElseThrow(() -> new AuthorNotFoundException(authorId));
        Article entity = articleMapper.toArticle(articleDto);
        entity.setAuthor(author);
        LocalDateTime now = LocalDateTime.now(clock);
        entity.setDateCreated(now);
        entity.setDateUpdated(now);
        Article savedEntity = articleRepository.save(entity);
        return articleMapper.toArticleDto(savedEntity);
    }

    @Transactional(readOnly = true)
    @Override
    public ArticleDto get(Long id) {
        return articleRepository.findById(id)
            .map(articleMapper::toArticleDto)
            .orElseThrow(() -> new ArticleNotFoundException(id));
    }

    @CustomLog
    @Transactional
    @Override
    public void update(Long id, ArticleUpdateDto articleUpdateDto) {
        articleRepository.findById(id)
            .map(article -> {
                articleMapper.toArticle(articleUpdateDto, article);
                article.setDateUpdated(LocalDateTime.now(clock));
                Article savedArticle = articleRepository.save(article);
                return articleMapper.toArticleDto(savedArticle);
            }).orElseThrow(() -> new ArticleNotFoundException(id));
    }

    @CustomLog
    @Transactional
    @Override
    public void delete(Long id) {
        if (!articleRepository.existsById(id)) {
            throw new ArticleNotFoundException(id);
        }
        articleRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public List<ArticleDto> getAll(Integer pageNo, Integer pageSize, String sortBy) {
        Pageable pageRequest = PageRequest.of(pageNo, pageSize, Sort.by(sortBy));
        Slice<Article> pagedResult = articleRepository.findAll(pageRequest);
        return articleMapper.toArticleDtoList(pagedResult.getContent());
    }

    @Transactional(readOnly = true)
    @Override
    public Slice<ArticleDto> getAll(Pageable pageable) {
        Slice<Article> pagedResult = articleRepository.findAll(pageable);
        return pagedResult.map(articleMapper::toArticleDto);
    }
}
