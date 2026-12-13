package com.courseregistration.course.service;

import com.courseregistration.course.exception.CourseCapacityException;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Component
public class CourseDependencies {
    private final DiscoveryClient discovery;
    private final RestClient client;

    public CourseDependencies(DiscoveryClient discovery) {
        this.discovery = discovery;
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);
        this.client = RestClient.builder().requestFactory(factory).build();
    }

    public void requireNoEnrollments(Long id) {
        if (hasRecords("enrollment-service", "/api/enrollments/course/", id)) {
            throw new CourseCapacityException("Course still has enrollment records or requests; remove them first");
        }
    }

    public void requireNoGrades(Long id) {
        if (hasRecords("grade-service", "/api/grades/course/", id)) {
            throw new CourseCapacityException("Credit hours and semester are protected because recorded grades depend on this course");
        }
    }

    private boolean hasRecords(String service, String path, Long id) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof JwtAuthenticationToken jwt)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Administrator authentication required");
        }
        try {
            var instances = discovery.getInstances(service);
            if (instances.isEmpty()) throw new IllegalStateException("Service unavailable");
            List<?> records = client.get()
                .uri(instances.get(0).getUri().toString() + path + id)
                .headers(headers -> headers.setBearerAuth(jwt.getToken().getTokenValue()))
                .retrieve().body(List.class);
            if (records == null) throw new IllegalStateException("Empty dependency response");
            return !records.isEmpty();
        } catch (RuntimeException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Cannot verify course dependencies; retry when " + service + " is available", ex);
        }
    }
}
