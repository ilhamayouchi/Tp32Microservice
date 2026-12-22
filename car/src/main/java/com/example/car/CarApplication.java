package com.example.car;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.CommandLineRunner;
import com.example.car.entities.Car;
import com.example.car.repositories.CarRepository;
import java.util.List;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class CarApplication {

    public static void main(String[] args) {
        SpringApplication.run(CarApplication.class, args);
    }

    @Bean
    public RestTemplate restTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(5000);
        requestFactory.setReadTimeout(5000);
        restTemplate.setRequestFactory(requestFactory);

        return restTemplate;
    }

    @Bean
    CommandLineRunner initializeDemoDatabase(CarRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.saveAll(List.of(
                    new Car(null, "Renault", "Clio", "12345-A-6", 1L),
                    new Car(null, "Dacia", "Logan", "23456-B-6", 2L),
                    new Car(null, "Toyota", "Yaris", "34567-C-6", 3L)
                ));
            }
        };
    }
}
