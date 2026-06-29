package ynu.edu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import ynu.edu.loadbalancer.ConfigurableLoadBalancerConfig;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@LoadBalancerClient(name = "service-business", configuration = ConfigurableLoadBalancerConfig.class)
public class Order13002Application {
    public static void main(String[] args) {
        SpringApplication.run(Order13002Application.class, args);
    }
}
