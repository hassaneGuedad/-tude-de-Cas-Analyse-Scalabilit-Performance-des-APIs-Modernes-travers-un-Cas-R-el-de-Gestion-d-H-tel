package com.hotel.ws;

import hotel.com.ws.GetReservationRequest;
import hotel.com.ws.GetReservationResponse;
import hotel.com.ws.ReservationSoap;
import com.hotel.entities.Reservation;
import com.hotel.services.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

@Endpoint
@RequiredArgsConstructor
public class ReservationSoapEndpoint {
    private static final String NAMESPACE_URI = "http://com.hotel/ws";
    private final ReservationService reservationService;

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getReservationRequest")
    @ResponsePayload
    public GetReservationResponse getReservation(@RequestPayload GetReservationRequest request) {
        GetReservationResponse response = new GetReservationResponse();
        Reservation reservation = reservationService.getReservationById(request.getId()).orElse(null);

        if (reservation != null) {
            ReservationSoap soapRes = new ReservationSoap();
            soapRes.setId(reservation.getId());
            soapRes.setClientName(reservation.getClient().getNom() + " " + reservation.getClient().getPrenom());
            soapRes.setChambreType(reservation.getChambre().getType());
            soapRes.setDateDebut(reservation.getDateDebut().toString());
            soapRes.setDateFin(reservation.getDateFin().toString());
            response.setReservation(soapRes);
        }

        return response;
    }
}
