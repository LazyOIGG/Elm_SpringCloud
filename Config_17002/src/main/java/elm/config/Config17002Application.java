package elm.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

@SpringBootApplication
@EnableConfigServer
public class Config17002Application {
    public static void main(String[] args) {
        SpringApplication.run(Config17002Application.class, args);
    }
}
