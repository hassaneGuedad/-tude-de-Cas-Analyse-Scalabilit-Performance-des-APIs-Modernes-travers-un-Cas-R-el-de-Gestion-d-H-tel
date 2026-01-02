# Étude de Cas : Analyse Scalabilité/Performance des APIs Modernes

Ce projet est une étude comparative des performances et de la scalabilité de quatre protocoles d'API modernes : **REST**, **SOAP**, **GraphQL**, et **gRPC**, à travers un cas réel de gestion de réservations d'hôtel.

## Architecture

- **Backend** : Spring Boot 3.2.1
  - REST : Endpoint standard `@RestController`
  - SOAP : Spring Web Services avec JAXB2
  - GraphQL : Spring for GraphQL
  - gRPC : net.devh grpc-server-spring-boot-starter
- **Base de Données** : H2 (In-memory) pour la simplicité des tests.
- **Frontend** : React.js (Vite) pour tester les opérations CRUD.
- **Benchmarking** : k6 pour simuler la charge et mesurer les performances.

## Structure du Projet

- `hotel-reservation-api/` : Application Backend Spring Boot.
- `hotel-reservation-client/` : Application Frontend React.
- `benchmarks/` : Scripts de tests de charge k6.

## Installation et Lancement

### Backend
```bash
cd hotel-reservation-api
mvn spring-boot:run
```
- REST : `http://localhost:8082/api/reservations`
- SOAP : `http://localhost:8082/ws/reservations.wsdl`
- GraphQL : `http://localhost:8082/graphiql`
- gRPC : `localhost:9091`

### Frontend
```bash
cd hotel-reservation-client
npm install
npm run dev
```

### Benchmarks
```bash
k6 run benchmarks/benchmark.js
```

## Objectifs de l'Étude
Comparer les protocoles selon :
1. **Latence** : Temps moyen de réponse.
2. **Débit (Throughput)** : Requêtes par seconde.
3. **Consommation des Ressources** : CPU et Mémoire.
4. **Simplicité et Sécurité**.
