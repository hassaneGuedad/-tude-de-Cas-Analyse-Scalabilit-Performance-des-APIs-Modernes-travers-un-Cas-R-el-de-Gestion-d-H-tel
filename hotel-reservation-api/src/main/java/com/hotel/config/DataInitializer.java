package com.hotel.config;

import com.hotel.entities.Client;
import com.hotel.entities.Chambre;
import com.hotel.repositories.ClientRepository;
import com.hotel.repositories.ChambreRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner start(ClientRepository clientRepository, ChambreRepository chambreRepository) {
        return args -> {
            clientRepository.save(new Client(null, "Guedad", "Hassane", "hassane@example.com", "06000000"));
            clientRepository.save(new Client(null, "Doe", "John", "john@example.com", "07000000"));

            chambreRepository.save(new Chambre(null, "SIMPLE", 50.0, true));
            chambreRepository.save(new Chambre(null, "DOUBLE", 80.0, true));
            chambreRepository.save(new Chambre(null, "SUITE", 150.0, true));
        };
    }
}
