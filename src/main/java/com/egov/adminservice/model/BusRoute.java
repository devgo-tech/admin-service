package com.egov.adminservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "bus_routes")
public class BusRoute {
    @Id
    private String busNumber;
    private String source;
    private String destination;
    private double price;
    private int totalSeats;
}