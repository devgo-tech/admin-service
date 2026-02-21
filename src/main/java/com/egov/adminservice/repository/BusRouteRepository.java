package com.egov.adminservice.repository;

import com.egov.adminservice.model.BusRoute;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BusRouteRepository extends MongoRepository<BusRoute, String> {}