package com.thymeleaf.moviebookingapp01.service;

import com.thymeleaf.moviebookingapp01.model.Booking;

public interface BookingService {

    Booking bookTicket(Booking booking, Long movieId);

    void cancelBooking(Long bookingId);

}