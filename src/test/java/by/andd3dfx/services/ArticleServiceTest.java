package by.andd3dfx.services;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.lenient;

import by.andd3dfx.dto.ArticleDto;
import by.andd3dfx.dto.ArticleUpdateDto;
import by.andd3dfx.dto.AuthorDto;
import by.andd3dfx.mappers.ArticleMapper;
import by.andd3dfx.persistence.dao.ArticleRepository;
import by.andd3dfx.persistence.dao.AuthorRepository;
import by.andd3dfx.persistence.entities.Article;
import by.andd3dfx.persistence.entities.Author;
import by.andd3dfx.exceptions.ArticleNotFoundException;
import by.andd3dfx.exceptions.AuthorNotFoundException;
import by.andd3dfx.services.impl.ArticleService;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    @Mock
    private ArticleRepository articleRepositoryMock;

    @Mock
    private AuthorRepository authorRepositoryMock;

    @Mock
    private ArticleMapper articleMapperMock;

    @Mock
    private Clock clockMock;
    private Clock fixedClock;

    @InjectMocks
    private ArticleService articleService;

    @BeforeEach
    public void before() {
        fixedClock = Clock.fixed(Instant.parse("2014-12-22T10:15:30.00Z"), ZoneId.systemDefault());
        // Allow unnecessary stubbing:
        lenient().doReturn(fixedClock.instant()).when(clockMock).instant();
        lenient().doReturn(fixedClock.getZone()).when(clockMock).getZone();
    }

    @Test
    void create() {
        final Long AUTHOR_ID = 1L;
        ArticleDto articleDto = new ArticleDto();
        AuthorDto authorDto = new AuthorDto();
        authorDto.setId(AUTHOR_ID);
        articleDto.setAuthor(authorDto);
        Article article = new Article();
        Author author = new Author();
        author.setId(AUTHOR_ID);
        Article updatedArticle = new Article();
        ArticleDto updatedArticleDto = new ArticleDto();

        Mockito.when(authorRepositoryMock.findById(AUTHOR_ID)).thenReturn(Optional.of(author));
        Mockito.when(articleMapperMock.toArticle(articleDto)).thenReturn(article);
        Mockito.when(articleRepositoryMock.save(article)).thenReturn(updatedArticle);
        Mockito.when(articleMapperMock.toArticleDto(updatedArticle)).thenReturn(updatedArticleDto);

        ArticleDto result = articleService.create(articleDto);

        Mockito.verify(authorRepositoryMock).findById(AUTHOR_ID);
        Mockito.verify(articleMapperMock).toArticle(articleDto);
        assertSame(author, article.getAuthor());
        LocalDateTime expectedDate = LocalDateTime.ofInstant(fixedClock.instant(), fixedClock.getZone());
        assertThat(article.getDateCreated(), is(expectedDate));
        assertThat(article.getDateUpdated(), is(expectedDate));
        Mockito.verify(articleRepositoryMock).save(article);
        Mockito.verify(articleMapperMock).toArticleDto(updatedArticle);
        assertThat(result, is(updatedArticleDto));
    }

    @Test
    void createWithAbsentAuthor() {
        final Long AUTHOR_ID = 1L;
        ArticleDto articleDto = new ArticleDto();
        AuthorDto authorDto = new AuthorDto();
        authorDto.setId(AUTHOR_ID);
        articleDto.setAuthor(authorDto);

        Mockito.when(authorRepositoryMock.findById(AUTHOR_ID)).thenReturn(Optional.empty());

        assertThrows(AuthorNotFoundException.class, () -> articleService.create(articleDto));

        Mockito.verify(authorRepositoryMock).findById(AUTHOR_ID);
        Mockito.verifyNoInteractions(articleMapperMock, articleRepositoryMock);
    }

    @Test
    public void get() {
        final Long ARTICLE_ID = 123L;
        Article article = new Article();
        Optional<Article> optionalArticle = Optional.of(article);
        ArticleDto articleDto = new ArticleDto();
        Mockito.when(articleRepositoryMock.findById(ARTICLE_ID)).thenReturn(optionalArticle);
        Mockito.when(articleMapperMock.toArticleDto(article)).thenReturn(articleDto);

        ArticleDto result = articleService.get(ARTICLE_ID);

        Mockito.verify(articleRepositoryMock).findById(ARTICLE_ID);
        Mockito.verify(articleMapperMock).toArticleDto(article);
        assertThat(result, is(articleDto));
    }

    @Test
    public void getAbsentArticle() {
        final Long ARTICLE_ID = 123L;
        Optional<Article> optionalArticle = Optional.empty();
        Mockito.when(articleRepositoryMock.findById(ARTICLE_ID)).thenReturn(optionalArticle);

        try {
            articleService.get(ARTICLE_ID);

            fail("Exception should be thrown");
        } catch (ArticleNotFoundException ex) {
            Mockito.verify(articleRepositoryMock).findById(ARTICLE_ID);
        }
    }

    @Test
    void update() {
        final Long ARTICLE_ID = 123L;
        Article article = new Article();
        Article savedArticle = new Article();
        Optional<Article> optionalArticle = Optional.of(article);
        ArticleUpdateDto articleUpdateDto = new ArticleUpdateDto();
        ArticleDto updatedArticleDto = new ArticleDto();
        updatedArticleDto.setTitle("New title");

        Mockito.when(articleRepositoryMock.findById(ARTICLE_ID)).thenReturn(optionalArticle);
        Mockito.when(articleRepositoryMock.save(article)).thenReturn(savedArticle);
        Mockito.when(articleMapperMock.toArticleDto(savedArticle)).thenReturn(updatedArticleDto);

        articleService.update(ARTICLE_ID, articleUpdateDto);

        Mockito.verify(articleRepositoryMock).findById(ARTICLE_ID);
        Mockito.verify(articleMapperMock).toArticle(articleUpdateDto, article);
        assertThat("Wrong date updated", article.getDateUpdated(),
            is(LocalDateTime.ofInstant(fixedClock.instant(), fixedClock.getZone())));
        Mockito.verify(articleRepositoryMock).save(article);
        Mockito.verify(articleMapperMock).toArticleDto(savedArticle);
    }

    @Test
    void updateAbsentArticle() {
        final Long ARTICLE_ID = 123L;
        Optional<Article> optionalArticle = Optional.empty();
        Mockito.when(articleRepositoryMock.findById(ARTICLE_ID)).thenReturn(optionalArticle);
        ArticleUpdateDto articleUpdateDto = new ArticleUpdateDto();

        try {
            articleService.update(ARTICLE_ID, articleUpdateDto);

            fail("Exception should be thrown");
        } catch (ArticleNotFoundException ex) {
            Mockito.verify(articleRepositoryMock).findById(ARTICLE_ID);
        }
    }

    @Test
    void delete() {
        final Long ARTICLE_ID = 123L;
        Mockito.when(articleRepositoryMock.existsById(ARTICLE_ID)).thenReturn(true);

        articleService.delete(ARTICLE_ID);

        Mockito.verify(articleRepositoryMock).deleteById(ARTICLE_ID);
    }

    @Test
    void deleteAbsentArticle() {
        final Long ARTICLE_ID = 123L;
        Mockito.when(articleRepositoryMock.existsById(ARTICLE_ID)).thenReturn(false);

        try {
            articleService.delete(ARTICLE_ID);

            fail("Exception should be thrown");
        } catch (ArticleNotFoundException ex) {
            assertThat("Wrong message", ex.getMessage(), is("Could not find an article by id=" + ARTICLE_ID));
        }
    }

    @Test
    void getAll() {
        final Integer pageNo = 2;
        final Integer pageSize = 20;
        final String sortBy = "title";
        final Pageable pageRequest = PageRequest.of(pageNo, pageSize, Sort.by(sortBy));

        final List<Article> articles = Arrays.asList(new Article());
        final Slice<Article> pagedResult = new PageImpl<>(articles, pageRequest, articles.size());
        final List<ArticleDto> articleDtoList = Arrays.asList(new ArticleDto());

        Mockito.doReturn(pagedResult).when(articleRepositoryMock).findAll(pageRequest);
        Mockito.doReturn(articleDtoList).when(articleMapperMock).toArticleDtoList(articles);

        List<ArticleDto> result = articleService.getAll(pageNo, pageSize, sortBy);

        Mockito.verify(articleRepositoryMock).findAll(pageRequest);
        Mockito.verify(articleMapperMock).toArticleDtoList(articles);
        assertThat(result, is(articleDtoList));
    }

    @Test
    void getAllPaged() {
        final Integer pageNo = 2;
        final Integer pageSize = 20;
        final String sortBy = "title";
        final Pageable pageRequest = PageRequest.of(pageNo, pageSize, Sort.by(sortBy));

        final List<Article> articles = Arrays.asList(new Article());
        final Slice<Article> pagedResult = new PageImpl<>(articles, pageRequest, articles.size());
        final List<ArticleDto> articleDtoList = Arrays.asList(new ArticleDto());

        Mockito.doReturn(pagedResult).when(articleRepositoryMock).findAll(pageRequest);
        Mockito.doReturn(articleDtoList.get(0)).when(articleMapperMock).toArticleDto(articles.get(0));

        Slice<ArticleDto> result = articleService.getAll(pageRequest);

        Mockito.verify(articleRepositoryMock).findAll(pageRequest);
        Mockito.verify(articleMapperMock).toArticleDto(articles.get(0));
        assertThat(result.getContent().size(), is(1));
        assertThat(result.getContent().get(0), is(articleDtoList.get(0)));
    }
}
