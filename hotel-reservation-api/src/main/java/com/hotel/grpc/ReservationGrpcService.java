package com.hotel.grpc;

import com.hotel.entities.Reservation;
import com.hotel.entities.Client;
import com.hotel.entities.Chambre;
import com.hotel.repositories.ClientRepository;
import com.hotel.repositories.ChambreRepository;
import com.hotel.services.ReservationService;
import com.hotel.grpc.ReservationServiceGrpc;
import com.hotel.grpc.GetReservationRequest;
import com.hotel.grpc.ReservationResponse;
import com.hotel.grpc.CreateReservationRequest;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import java.time.LocalDate;

@GrpcService
@RequiredArgsConstructor
public class ReservationGrpcService extends ReservationServiceGrpc.ReservationServiceImplBase {
    private final ReservationService reservationService;
    private final ClientRepository clientRepository;
    private final ChambreRepository chambreRepository;

    @Override
    public void getReservation(GetReservationRequest request, StreamObserver<ReservationResponse> responseObserver) {
        Reservation reservation = reservationService.getReservationById(request.getId()).orElse(null);
        if (reservation != null) {
            responseObserver.onNext(mapToResponse(reservation));
        } else {
            responseObserver
                    .onError(io.grpc.Status.NOT_FOUND.withDescription("Reservation not found").asRuntimeException());
            return;
        }
        responseObserver.onCompleted();
    }

    @Override
    public void createReservation(CreateReservationRequest request,
            StreamObserver<ReservationResponse> responseObserver) {
        try {
            Client client = clientRepository.findById(request.getClientId()).orElseThrow();
            Chambre chambre = chambreRepository.findById(request.getChambreId()).orElseThrow();

            Reservation res = Reservation.builder()
                    .client(client)
                    .chambre(chambre)
                    .dateDebut(LocalDate.parse(request.getDateDebut()))
                    .dateFin(LocalDate.parse(request.getDateFin()))
                    .preferences(request.getPreferences())
                    .build();

            Reservation saved = reservationService.createReservation(res);
            responseObserver.onNext(mapToResponse(saved));
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    private ReservationResponse mapToResponse(Reservation reservation) {
        return ReservationResponse.newBuilder()
                .setId(reservation.getId())
                .setClientName(reservation.getClient().getNom() + " " + reservation.getClient().getPrenom())
                .setChambreType(reservation.getChambre().getType())
                .setDateDebut(reservation.getDateDebut().toString())
                .setDateFin(reservation.getDateFin().toString())
                .setPreferences(reservation.getPreferences() != null ? reservation.getPreferences() : "")
                .build();
    }
}
