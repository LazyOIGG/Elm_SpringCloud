package elm.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

@SpringBootApplication
@EnableConfigServer
public class Config17001Application {
    public static void main(String[] args) {
        SpringApplication.run(Config17001Application.class, args);
    }
}
