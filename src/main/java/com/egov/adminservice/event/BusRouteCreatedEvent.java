package com.egov.adminservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BusRouteCreatedEvent {
    private String busNumber;
    private int totalSeats; // total seats for the bus
}
