package com.thymeleaf.moviebookingapp01.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.thymeleaf.moviebookingapp01.model.Movie;
import com.thymeleaf.moviebookingapp01.repo.BookingRepository;
import com.thymeleaf.moviebookingapp01.repo.MovieRepository;

import jakarta.validation.Valid;

@Controller
public class MovieController {
	public final MovieRepository movieRepository;
	public final BookingRepository bookingRepository;
	
	public MovieController(MovieRepository movieRepository, BookingRepository bookingRepository) {
		super();
		this.movieRepository = movieRepository;
		this.bookingRepository = bookingRepository;
	}
	@GetMapping("/")
	public String home(Model model) {
		model.addAttribute("movies",movieRepository.findAll());
		return "index";
	}
	
	@GetMapping("/movies")
	public String viewMovies(Model model) {

	    model.addAttribute(
	        "movies", movieRepository.findAll());

	    return "movies";
	}

	@GetMapping("/movies/add")
	public String addMovie(Model model) {

	    model.addAttribute("movie", new Movie());

	    return "movie-form";
	}

	@PostMapping("/movies/save")
	public String saveMovie(
	        @Valid @ModelAttribute("movie") Movie movie,
	        BindingResult result,
	        Model model) {
		if(result.hasErrors()) {
			return "movie-form";
		}
		if(movie.getId()==null) {
			movie.setAvailableSeats(movie.getTotalSeats());
		}else {
			Movie existing = movieRepository.findById(movie.getId()).orElseThrow();
			
			int alreadyBooked =existing.getTotalSeats()-existing.getAvailableSeats();
			
			if(movie.getTotalSeats()<alreadyBooked) {
				result.rejectValue("totalSeats", "invalid","Total seats cannot be less than already booked seats");
				return "movie-form";
			}
			movie.setAvailableSeats(movie.getTotalSeats()-alreadyBooked);
		}
		movieRepository.save(movie);
		return "redirect:/movies";
	}
	@GetMapping("/movies/edit/{id}")
	public String editMovie(@PathVariable Long id,Model model) {
		Movie movie = movieRepository.findById(id).orElseThrow();
		model.addAttribute("movie", movie);
		return "movie-form";
	}
	@PostMapping("/movies/delete/{id}")
	public String deleteMovie(@PathVariable Long id) {
		//do not delete a movie that has booking
		if(bookingRepository.existsByMovieId(id)) {
			return "redirect:/movies?error=bookings";
		}
		movieRepository.deleteById(id);

		return "redirect:/movies";
	}
			
	
	

}
