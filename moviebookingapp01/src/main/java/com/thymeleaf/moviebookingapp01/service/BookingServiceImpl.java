package com.thymeleaf.moviebookingapp01.service;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.thymeleaf.moviebookingapp01.model.Booking;
import com.thymeleaf.moviebookingapp01.model.Movie;
import com.thymeleaf.moviebookingapp01.repo.BookingRepository;
import com.thymeleaf.moviebookingapp01.repo.MovieRepository;

import jakarta.transaction.Transactional;

@Service
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final MovieRepository movieRepository;

    public BookingServiceImpl(
            BookingRepository bookingRepository,
            MovieRepository movieRepository) {
        this.bookingRepository = bookingRepository;
        this.movieRepository = movieRepository;
    }

    @Override
    @Transactional
    public Booking bookTicket(Booking booking, Long movieId) {

        // 1. Retrieve movie
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Movie not found"));

        // 2. Validate seats
        int requestedSeats = booking.getSeatsBooked();

        if (requestedSeats <= 0) {
            throw new IllegalArgumentException(
                    "Number of seats must be greater than zero");
        }

        if (requestedSeats > movie.getAvailableSeats()) {
            throw new IllegalArgumentException(
                    "Only " + movie.getAvailableSeats()
                    + " seats are available");
        }

        // 3. Calculate total amount
        BigDecimal totalAmount = movie.getPrice()
                .multiply(BigDecimal.valueOf(requestedSeats));

        // 4. Update available seats
        movie.setAvailableSeats(
                movie.getAvailableSeats() - requestedSeats);

        // 5. Set booking details
        booking.setMovie(movie);
        booking.setTotalAmount(totalAmount);
        booking.setBookingDate(LocalDateTime.now());

        // 6. Save booking
        movieRepository.save(movie);

        return bookingRepository.save(booking);
    }

    @Override
    @Transactional
    public void cancelBooking(Long bookingId) {

        // 1. Retrieve booking
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Booking not found"));

        // 2. Retrieve associated movie
        Movie movie = booking.getMovie();

        // 3. Restore available seats
        movie.setAvailableSeats(
                movie.getAvailableSeats() + booking.getSeatsBooked());

        // 4. Save movie
        movieRepository.save(movie);

        // 5. Delete booking
        bookingRepository.delete(booking);
    }
}