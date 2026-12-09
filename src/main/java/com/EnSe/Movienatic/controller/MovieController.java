package com.EnSe.Movienatic.controller;

import java.util.List;
import com.EnSe.Movienatic.dto.GenreDto;
import com.EnSe.Movienatic.dto.MovieDto;
import com.EnSe.Movienatic.dto.MovieFilter;
import com.EnSe.Movienatic.dto.MoviePageResponse;
import com.EnSe.Movienatic.security.RateLimited;
import com.EnSe.Movienatic.service.MovieService;
import com.fasterxml.jackson.annotation.JsonView;

import java.time.temporal.ChronoUnit;

import org.springframework.dao.TransientDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/movies")
public class MovieController {

    // Tamaño de página por defecto: 4 columnas x 5 filas = 20 películas
    private static final int DEFAULT_PAGE_SIZE = 20;

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    // Paginación offset: ?page=0&size=20 (permite saltar a cualquier página)
    // Se usa MoviePageResponse en vez de Page directamente para que @JsonView
    // aplique SummaryView sobre el contenido sin conflictos con el wrapper de
    // Spring Data (PageImpl).
    @GetMapping("")
    @RateLimited(capacity = 60, duration = 1, unit = ChronoUnit.MINUTES)
    // Se intentará emplear el endpoint 4 veces (original+reintentos). Los
    // reintentos
    // sucederán a los 0.5 segundos, y en cada uno consecutivo se duplicará el
    // tiempo (0.5,1,2)
    // Pero habrá una variabiliad en los intentos de 150 ms, y como máximo, estará 5
    // segundos reintentando
    @Retryable(includes = {
            TransientDataAccessException.class }, maxRetries = 3, delay = 500, multiplier = 2.0, maxDelay = 5000, jitter = 150, timeout = 6000)
    @JsonView(MovieDto.SummaryView.class)
    public ResponseEntity<MoviePageResponse> getMovies(
            @PageableDefault(size = DEFAULT_PAGE_SIZE) Pageable pageable, MovieFilter filter) {
        Page<MovieDto> page = movieService.getMovies(filter, pageable);
        MoviePageResponse response = new MoviePageResponse(
                page.getContent(),
                page.getTotalPages(),
                page.getTotalElements(),
                page.getNumber(),
                page.getSize());
        return ResponseEntity.ok(response);
    }

    // Solo consulta (GET)

    @GetMapping("/genres")
    public ResponseEntity<List<GenreDto>> getGenres() {
        return ResponseEntity.ok(movieService.getGenres());
    }

    @GetMapping("/{movieId}")
    @JsonView(MovieDto.SummaryView.class)
    public ResponseEntity<?> getMovieById(@PathVariable("movieId") Long movieId) {
        MovieDto movieDto = movieService.getMovieById(movieId);
        return ResponseEntity.ok(movieDto);
    }

    @GetMapping("/{movieId}/detail")
    @JsonView(MovieDto.DetailView.class)
    public ResponseEntity<?> getMovieByIdAll(@PathVariable("movieId") Long movieId) {
        MovieDto movieDto = movieService.getMovieById(movieId);
        return ResponseEntity.ok(movieDto);
    }

    @GetMapping("/{movieId}/casting")
    @JsonView(MovieDto.CastingView.class)
    public ResponseEntity<?> getCasting(@PathVariable("movieId") Long movieId) {
        MovieDto movieDto = movieService.getMovieById(movieId);
        return ResponseEntity.ok(movieDto);
    }

    @GetMapping("/{movieId}/review")
    @JsonView(MovieDto.ReviewView.class)
    public ResponseEntity<?> getReviews(@PathVariable("movieId") Long movieId) {
        MovieDto movieDto = movieService.getMovieById(movieId);
        return ResponseEntity.ok(movieDto);
    }

    @GetMapping("/{movieId}/reviews")
    public ResponseEntity<?> getReviewsByMovieId(@PathVariable("movieId") Long movieId) {
        MovieDto movie = movieService.getMovieById(movieId);
        return ResponseEntity.ok(movie.reviews());
    }
}