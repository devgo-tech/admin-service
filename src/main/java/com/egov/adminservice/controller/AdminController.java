package com.egov.adminservice.controller;

import com.egov.adminservice.event.BusRouteCreatedEvent;
import com.egov.adminservice.model.BusRoute;
import com.egov.adminservice.repository.BusRouteRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/admin/routes")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private BusRouteRepository repository;

    @Autowired
    private  KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    // -------------------------------
    // Add a new bus route
    // -------------------------------
    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public BusRoute addRoute(@RequestBody BusRoute route) {
        try {
            BusRoute saved = repository.save(route);
            logger.info("Bus route added: {}", saved.getBusNumber());

            // Publish Kafka event to inventory
            Map<String, Object> routeEvent = objectMapper.convertValue(saved, Map.class);
            kafkaTemplate.send("bus.route.created", routeEvent);
            logger.info("Published bus.route.created event for bus {}", saved.getBusNumber());

            return saved;
        } catch (Exception ex) {
            logger.error("Error adding bus route {}: {}", route.getBusNumber(), ex.getMessage(), ex);
            throw new RuntimeException("Failed to add bus route: " + route.getBusNumber());
        }
    }

    // -------------------------------
    // Fetch all routes
    // -------------------------------
    @GetMapping
    public List<BusRoute> getAllRoutes(@RequestHeader("Authorization") String authorizationHeader) {
        try {
            List<BusRoute> routes = repository.findAll();
            logger.info("Fetched {} bus routes", routes.size());
            return routes;
        } catch (Exception ex) {
            logger.error("Error fetching bus routes: {}", ex.getMessage(), ex);
            throw new RuntimeException("Failed to fetch bus routes");
        }
    }

    // -------------------------------
    // Fetch route by busNumber
    // -------------------------------
    @GetMapping("/{busNumber}")
    public BusRoute getBusDetails(@PathVariable String busNumber,
                                  @RequestHeader("Authorization") String authorizationHeader) {
        try {
            Optional<BusRoute> routeOpt = repository.findById(busNumber);
            if (routeOpt.isEmpty()) {
                logger.warn("Bus route not found: {}", busNumber);
                throw new RuntimeException("Bus route not found: " + busNumber);
            }
            logger.info("Fetched bus route details for bus {}", busNumber);
            return routeOpt.get();
        } catch (Exception ex) {
            logger.error("Error fetching bus route {}: {}", busNumber, ex.getMessage(), ex);
            throw new RuntimeException("Failed to fetch bus route: " + busNumber);
        }
    }

    // -------------------------------
    // Update a bus route
    // -------------------------------
    @PutMapping("/{busNumber}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public BusRoute updateRoute(@PathVariable String busNumber, @RequestBody BusRoute route) {
        try {
            if (!repository.existsById(busNumber)) {
                logger.warn("Bus route not found for update: {}", busNumber);
                throw new RuntimeException("Bus route not found: " + busNumber);
            }
            route.setBusNumber(busNumber);
            BusRoute updated = repository.save(route);
            logger.info("Bus route updated: {}", busNumber);

            // Publish Kafka event for update if needed
            Map<String, Object> routeEvent = objectMapper.convertValue(updated, Map.class);
            kafkaTemplate.send("bus.route.updated", routeEvent);
            logger.info("Published bus.route.updated event for bus {}", busNumber);

            return updated;
        } catch (Exception ex) {
            logger.error("Error updating bus route {}: {}", busNumber, ex.getMessage(), ex);
            throw new RuntimeException("Failed to update bus route: " + busNumber);
        }
    }

    // -------------------------------
    // Delete a bus route
    // -------------------------------
    @DeleteMapping("/{busNumber}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<String> deleteRoute(@PathVariable String busNumber) {
        try {
            if (!repository.existsById(busNumber)) {
                logger.warn("Bus route not found for deletion: {}", busNumber);
                throw new RuntimeException("Bus route not found: " + busNumber);
            }
            repository.deleteById(busNumber);
            logger.info("Bus route deleted: {}", busNumber);

            // Publish Kafka event for deletion if needed
            kafkaTemplate.send("bus.route.deleted", Map.of("busNumber", busNumber));
            logger.info("Published bus.route.deleted event for bus {}", busNumber);
            return ResponseEntity.ok("Bus Route Deleted successfully");
        } catch (Exception ex) {
            logger.error("Error deleting bus route {}: {}", busNumber, ex.getMessage(), ex);
            throw new RuntimeException("Failed to delete bus route: " + busNumber);
        }
    }

    }
