package com.featureflow.analyticsservice.repository;

import com.featureflow.analyticsservice.document.FlagEvent;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FlagEventRepository extends MongoRepository<FlagEvent, String> {
    List<FlagEvent> findByFlagKeyOrderByTimestampDesc(String flagKey);
    List<FlagEvent> findByEventTypeOrderByTimestampDesc(String eventType);
}
