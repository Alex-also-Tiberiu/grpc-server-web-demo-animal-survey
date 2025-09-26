package com.animal.survey.service;

import com.animal.survey.WeatherRequest;
import com.animal.survey.WeatherResponse;
import com.animal.survey.WeatherServiceGrpc;
import io.grpc.stub.StreamObserver;

import java.time.Instant;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Estende la classe generata WeatherServiceGrpc.WeatherServiceImplBase
 * (generata dal proto). Streaming di un messaggio al secondo.
 */
public class WeatherGrpcService extends WeatherServiceGrpc.WeatherServiceImplBase {
    private final Random rnd = new Random();

    @Override
    public void getWeatherStream( WeatherRequest request, StreamObserver<WeatherResponse> responseObserver) {
        String city = request.getCity();

        ScheduledExecutorService exec = Executors.newSingleThreadScheduledExecutor();

        final int[] counter = {0};
        final int maxMessages = 300; // stream per 300 messaggi (personalizza)

        exec.scheduleAtFixedRate(() -> {
            try {
                if (counter[0] >= maxMessages) {
                    responseObserver.onCompleted();
                    exec.shutdown();
                    return;
                }
                counter[0]++;

                int temp = 5 + rnd.nextInt(21); // 5..25
                String cond = temp < 8 ? "Snow" : temp < 15 ? "Cloudy" : "Sunny";

                WeatherResponse resp = WeatherResponse.newBuilder()
                        .setTemperature(temp)
                        .setCondition(cond)
                        .setTimestamp(Instant.now().toEpochMilli())
                        .build();

                responseObserver.onNext(resp);
            } catch (Exception ex) {
                responseObserver.onError(ex);
                exec.shutdown();
            }
        }, 0, 1, TimeUnit.SECONDS);
    }
}
