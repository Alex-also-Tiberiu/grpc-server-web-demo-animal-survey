package com.animal.survey.service;

import com.panda.grpc.proto.*;
import io.grpc.stub.StreamObserver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.grpc.server.service.GrpcService;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@GrpcService
public class AnimalServiceImpl extends AnimalServiceGrpc.AnimalServiceImplBase {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void listAnimals(Empty request, StreamObserver<AnimalListResponse> responseObserver) {
        List<Map<String, Object>> animals = jdbcTemplate.queryForList("SELECT * FROM animal");

        AnimalListResponse.Builder builder = AnimalListResponse.newBuilder();
        for (Map<String, Object> a : animals) {
            AnimalInfo info = AnimalInfo.newBuilder()
                    .setId((Long)a.get("id"))
                    .setName((String)a.get("name"))
                    .setSpecies((String)a.get("species"))
                    .setBreed((String)a.get("breed"))
                    .setGender((String)a.get("gender"))
                    .build();
            builder.addAnimals(info);
        }

        responseObserver.onNext(builder.build());
        responseObserver.onCompleted();
    }

    @Override
    public void getLastLocation(AnimalRequest request, StreamObserver<LocationResponse> responseObserver) {
        Long animalId = request.getAnimalId();
        Map<String, Object> loc = jdbcTemplate.queryForMap(
                "SELECT * FROM location WHERE animal_id = ? ORDER BY timestamp DESC LIMIT 1", animalId
        );

        LocationResponse response = LocationResponse.newBuilder()
                .setAnimalId(animalId)
                .setLatitude(((BigDecimal) loc.get("latitude")).doubleValue())
                .setLongitude(((BigDecimal) loc.get("longitude")).doubleValue())
                .setDescription((String) loc.get("description"))
                .setTimestamp(loc.get("timestamp").toString())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getObservations( AnimalRequest request, StreamObserver<ObservationListResponse> responseObserver) {
        Long animalId = request.getAnimalId();
        List<Map<String, Object>> observations = jdbcTemplate.queryForList(
                "SELECT * FROM observation WHERE animal_id = ?", animalId
        );

        ObservationListResponse.Builder builder = ObservationListResponse.newBuilder();
        for (Map<String, Object> o : observations) {
            Observation obs = Observation.newBuilder()
                    .setId((Long) o.get("id"))
                    .setObserverName((String) o.get("observer_name"))
                    .setType((String) o.get("type"))
                    .setDescription((String) o.get("description"))
                    .setCreatedAt(o.get("created_at").toString())
                    .build();
            builder.addObservations(obs);
        }

        responseObserver.onNext(builder.build());
        responseObserver.onCompleted();
    }
}