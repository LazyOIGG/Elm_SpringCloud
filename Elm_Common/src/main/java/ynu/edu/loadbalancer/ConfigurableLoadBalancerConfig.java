package ynu.edu.loadbalancer;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.loadbalancer.core.RandomLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ReactorLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

public class ConfigurableLoadBalancerConfig {

    private static final String STRATEGY_PROPERTY = "elm.loadbalancer.strategy";
    private static final String RANDOM = "random";

    @Bean
    ReactorLoadBalancer<ServiceInstance> serviceInstanceLoadBalancer(
            Environment environment,
            LoadBalancerClientFactory loadBalancerClientFactory) {
        String serviceId = environment.getProperty(LoadBalancerClientFactory.PROPERTY_NAME);
        ObjectProvider<ServiceInstanceListSupplier> supplierProvider =
                loadBalancerClientFactory.getLazyProvider(serviceId, ServiceInstanceListSupplier.class);
        String strategy = environment.getProperty(STRATEGY_PROPERTY, "three-times");
        if (RANDOM.equalsIgnoreCase(strategy)) {
            return new RandomLoadBalancer(supplierProvider, serviceId);
        }
        return new ThreeTimesLoadBalancer(supplierProvider, serviceId);
    }
}
