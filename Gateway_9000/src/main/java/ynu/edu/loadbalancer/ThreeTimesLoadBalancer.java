package ynu.edu.loadbalancer;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.DefaultResponse;
import org.springframework.cloud.client.loadbalancer.EmptyResponse;
import org.springframework.cloud.client.loadbalancer.Request;
import org.springframework.cloud.client.loadbalancer.Response;
import org.springframework.cloud.loadbalancer.core.NoopServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.core.ReactorServiceInstanceLoadBalancer;
import org.springframework.cloud.loadbalancer.core.SelectedInstanceCallback;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.util.function.SingletonSupplier;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class ThreeTimesLoadBalancer implements ReactorServiceInstanceLoadBalancer {

    private static final Log log = LogFactory.getLog(ThreeTimesLoadBalancer.class);

    private static final int REPEAT_COUNT = 3;

    private final String serviceId;

    private final SingletonSupplier<ServiceInstanceListSupplier> serviceInstanceListSupplier;

    private final AtomicInteger position = new AtomicInteger(0);

    public ThreeTimesLoadBalancer(ObjectProvider<ServiceInstanceListSupplier> serviceInstanceListSupplierProvider,
                                  String serviceId) {
        this.serviceId = serviceId;
        this.serviceInstanceListSupplier = SingletonSupplier
                .of(() -> serviceInstanceListSupplierProvider.getIfAvailable(NoopServiceInstanceListSupplier::new));
    }

    @SuppressWarnings("rawtypes")
    @Override
    public Mono<Response<ServiceInstance>> choose(Request request) {
        ServiceInstanceListSupplier supplier = serviceInstanceListSupplier.obtain();
        return supplier.get(request)
                .next()
                .map(instances -> processInstanceResponse(supplier, instances));
    }

    private Response<ServiceInstance> processInstanceResponse(ServiceInstanceListSupplier supplier,
                                                              List<ServiceInstance> instances) {
        Response<ServiceInstance> response = getInstanceResponse(instances);
        if (supplier instanceof SelectedInstanceCallback && response.hasServer()) {
            ((SelectedInstanceCallback) supplier).selectedServiceInstance(response.getServer());
        }
        return response;
    }

    private Response<ServiceInstance> getInstanceResponse(List<ServiceInstance> instances) {
        if (instances.isEmpty()) {
            if (log.isWarnEnabled()) {
                log.warn("No servers available for service: " + serviceId);
            }
            return new EmptyResponse();
        }
        if (instances.size() == 1) {
            return new DefaultResponse(instances.get(0));
        }

        List<ServiceInstance> orderedInstances = new ArrayList<>(instances);
        orderedInstances.sort(Comparator
                .comparing(ServiceInstance::getInstanceId, Comparator.nullsLast(String::compareTo))
                .thenComparing(ServiceInstance::getHost, Comparator.nullsLast(String::compareTo))
                .thenComparingInt(ServiceInstance::getPort));

        int current = position.getAndUpdate(value -> value == Integer.MAX_VALUE ? 0 : value + 1);
        int index = Math.floorMod(current / REPEAT_COUNT, orderedInstances.size());
        return new DefaultResponse(orderedInstances.get(index));
    }
}
