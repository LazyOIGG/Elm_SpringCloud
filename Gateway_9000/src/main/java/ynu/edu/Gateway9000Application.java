package ynu.edu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClients;
import ynu.edu.loadbalancer.ConfigurableLoadBalancerConfig;

@SpringBootApplication
@EnableDiscoveryClient
@LoadBalancerClients({
        @LoadBalancerClient(name = "service-user", configuration = ConfigurableLoadBalancerConfig.class),
        @LoadBalancerClient(name = "service-business", configuration = ConfigurableLoadBalancerConfig.class),
        @LoadBalancerClient(name = "service-cart", configuration = ConfigurableLoadBalancerConfig.class),
        @LoadBalancerClient(name = "service-order", configuration = ConfigurableLoadBalancerConfig.class)
})
public class Gateway9000Application {
    public static void main(String[] args) {
        SpringApplication.run(Gateway9000Application.class, args);
    }
}
