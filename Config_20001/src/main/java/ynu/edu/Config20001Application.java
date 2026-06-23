package ynu.edu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

@SpringBootApplication
@EnableConfigServer
public class Config20001Application {
    public static void main(String[] args) {
        SpringApplication.run(Config20001Application.class, args);
    }
}
