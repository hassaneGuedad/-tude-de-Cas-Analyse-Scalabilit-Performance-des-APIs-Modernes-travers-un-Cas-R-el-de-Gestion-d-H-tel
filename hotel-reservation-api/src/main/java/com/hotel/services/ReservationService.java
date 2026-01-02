package com.hotel.services;

import com.hotel.entities.Reservation;
import java.util.List;
import java.util.Optional;

public interface ReservationService {
    Reservation createReservation(Reservation reservation);

    Optional<Reservation> getReservationById(Long id);

    List<Reservation> getAllReservations();

    Reservation updateReservation(Long id, Reservation reservation);

    void deleteReservation(Long id);
}
