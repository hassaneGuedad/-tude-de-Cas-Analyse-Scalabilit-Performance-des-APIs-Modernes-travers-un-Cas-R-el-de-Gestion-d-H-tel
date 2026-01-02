package com.hotel.services;

import com.hotel.entities.Reservation;
import com.hotel.repositories.ReservationRepository;
import com.hotel.repositories.ClientRepository;
import com.hotel.repositories.ChambreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {
    private final ReservationRepository reservationRepository;
    private final ClientRepository clientRepository;
    private final ChambreRepository chambreRepository;

    @Override
    @Transactional
    public Reservation createReservation(Reservation reservation) {
        // Ensure client and chambre are attached to persistent context
        if (reservation.getClient() != null && reservation.getClient().getId() != null) {
            reservation.setClient(clientRepository.findById(reservation.getClient().getId()).orElseThrow());
        }
        if (reservation.getChambre() != null && reservation.getChambre().getId() != null) {
            reservation.setChambre(chambreRepository.findById(reservation.getChambre().getId()).orElseThrow());
        }
        return reservationRepository.save(reservation);
    }

    @Override
    public Optional<Reservation> getReservationById(Long id) {
        return reservationRepository.findById(id);
    }

    @Override
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    @Override
    @Transactional
    public Reservation updateReservation(Long id, Reservation reservation) {
        if (reservationRepository.existsById(id)) {
            reservation.setId(id);
            if (reservation.getClient() != null && reservation.getClient().getId() != null) {
                reservation.setClient(clientRepository.findById(reservation.getClient().getId()).orElseThrow());
            }
            if (reservation.getChambre() != null && reservation.getChambre().getId() != null) {
                reservation.setChambre(chambreRepository.findById(reservation.getChambre().getId()).orElseThrow());
            }
            return reservationRepository.save(reservation);
        }
        return null;
    }

    @Override
    public void deleteReservation(Long id) {
        reservationRepository.deleteById(id);
    }
}
