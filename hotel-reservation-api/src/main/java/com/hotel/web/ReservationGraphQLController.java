package com.hotel.web;

import com.hotel.entities.Reservation;
import com.hotel.entities.Client;
import com.hotel.entities.Chambre;
import com.hotel.repositories.ClientRepository;
import com.hotel.repositories.ChambreRepository;
import com.hotel.services.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class ReservationGraphQLController {
    private final ReservationService reservationService;
    private final ClientRepository clientRepository;
    private final ChambreRepository chambreRepository;

    @QueryMapping
    public List<Reservation> allReservations() {
        return reservationService.getAllReservations();
    }

    @QueryMapping
    public Reservation reservationById(@Argument Long id) {
        return reservationService.getReservationById(id).orElse(null);
    }

    @MutationMapping
    public Reservation createReservation(@Argument Map<String, Object> reservation) {
        Long clientId = Long.parseLong(reservation.get("clientId").toString());
        Long chambreId = Long.parseLong(reservation.get("chambreId").toString());

        Client client = clientRepository.findById(clientId).orElseThrow();
        Chambre chambre = chambreRepository.findById(chambreId).orElseThrow();

        Reservation res = Reservation.builder()
                .client(client)
                .chambre(chambre)
                .dateDebut(LocalDate.parse(reservation.get("dateDebut").toString()))
                .dateFin(LocalDate.parse(reservation.get("dateFin").toString()))
                .preferences((String) reservation.get("preferences"))
                .build();
        return reservationService.createReservation(res);
    }

    @MutationMapping
    public Boolean deleteReservation(@Argument Long id) {
        reservationService.deleteReservation(id);
        return true;
    }
}
