package com.ivanfranchin.moviesapi;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.moviesapi.movie.MovieRepository;
import com.ivanfranchin.moviesapi.movie.dto.AddMovieRequest;
import com.ivanfranchin.moviesapi.movie.dto.MovieResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class MoviesApiIntegrationTests {

  @Autowired private RestTestClient restTestClient;
  @Autowired private MovieRepository movieRepository;

  private static final String MOVIES_URL = "/api/movies";

  @BeforeEach
  void cleanDatabase() {
    movieRepository.deleteAll();
  }

  // -- helpers --

  private MovieResponse addMovie(String imdbId, String title, String director, int year) {
    AddMovieRequest request = new AddMovieRequest(imdbId, title, director, year);
    return restTestClient
        .post()
        .uri(MOVIES_URL)
        .contentType(MediaType.APPLICATION_JSON)
        .body(request)
        .exchange()
        .expectStatus()
        .isCreated()
        .returnResult(MovieResponse.class)
        .getResponseBody();
  }

  // -- GET /api/movies --

  @Test
  public void testGetMoviesReturnsEmptyListWhenNoMoviesExist() {
    MovieResponse[] movies =
        restTestClient
            .get()
            .uri(MOVIES_URL)
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(MovieResponse[].class)
            .getResponseBody();

    assertThat(movies).isEmpty();
  }

  @Test
  public void testGetMoviesReturnsPersistedMovies() {
    addMovie("tt0120804", "Resident Evil", "Paul W.S. Anderson", 2002);
    addMovie("tt0119698", "Princess Mononoke", "Hayao Miyazaki", 1997);

    MovieResponse[] movies =
        restTestClient
            .get()
            .uri(MOVIES_URL)
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(MovieResponse[].class)
            .getResponseBody();

    assertThat(movies).hasSize(2);
  }

  // -- GET /api/movies/{imdbId} --

  @Test
  public void testGetMovieReturnsCorrectMovieWhenFound() {
    addMovie("tt0120804", "Resident Evil", "Paul W.S. Anderson", 2002);

    MovieResponse body =
        restTestClient
            .get()
            .uri(MOVIES_URL + "/tt0120804")
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(MovieResponse.class)
            .getResponseBody();

    assertThat(body).isNotNull();
    assertThat(body.imdbId()).isEqualTo("tt0120804");
    assertThat(body.title()).isEqualTo("Resident Evil");
    assertThat(body.director()).isEqualTo("Paul W.S. Anderson");
    assertThat(body.year()).isEqualTo(2002);
  }

  @Test
  public void testGetMovieReturns404WhenNotFound() {
    restTestClient
        .get()
        .uri(MOVIES_URL + "/tt9999999")
        .exchange()
        .expectStatus()
        .isNotFound()
        .expectBody(String.class);
  }

  // -- POST /api/movies --

  @Test
  public void testAddMovieReturns201WithCreatedMovieBody() {
    AddMovieRequest request =
        new AddMovieRequest("tt0120804", "Resident Evil", "Paul W.S. Anderson", 2002);

    MovieResponse body =
        restTestClient
            .post()
            .uri(MOVIES_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .body(request)
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult(MovieResponse.class)
            .getResponseBody();

    assertThat(body).isNotNull();
    assertThat(body.imdbId()).isEqualTo("tt0120804");
    assertThat(body.title()).isEqualTo("Resident Evil");
  }

  @Test
  public void testAddMovieReturns400WhenImdbIdIsBlank() {
    AddMovieRequest request = new AddMovieRequest("", "Resident Evil", "Paul W.S. Anderson", 2002);

    restTestClient
        .post()
        .uri(MOVIES_URL)
        .contentType(MediaType.APPLICATION_JSON)
        .body(request)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody(String.class);
  }

  @Test
  public void testAddMovieReturns400WhenYearIsNegative() {
    AddMovieRequest request =
        new AddMovieRequest("tt0120804", "Resident Evil", "Paul W.S. Anderson", -1);

    restTestClient
        .post()
        .uri(MOVIES_URL)
        .contentType(MediaType.APPLICATION_JSON)
        .body(request)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody(String.class);
  }

  // -- DELETE /api/movies/{imdbId} --

  @Test
  public void testDeleteMovieReturns204AndRemovesIt() {
    addMovie("tt0120804", "Resident Evil", "Paul W.S. Anderson", 2002);

    restTestClient
        .delete()
        .uri(MOVIES_URL + "/tt0120804")
        .exchange()
        .expectStatus()
        .isNoContent()
        .expectBody(Void.class);

    // Verify movie is gone
    restTestClient
        .get()
        .uri(MOVIES_URL + "/tt0120804")
        .exchange()
        .expectStatus()
        .isNotFound()
        .expectBody(String.class);
  }

  @Test
  public void testDeleteMovieReturns404WhenNotFound() {
    restTestClient
        .delete()
        .uri(MOVIES_URL + "/tt9999999")
        .exchange()
        .expectStatus()
        .isNotFound()
        .expectBody(String.class);
  }
}
