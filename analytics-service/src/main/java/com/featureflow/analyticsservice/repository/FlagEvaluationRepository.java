package com.featureflow.analyticsservice.repository;

import com.featureflow.analyticsservice.document.FlagEvaluation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface FlagEvaluationRepository extends MongoRepository<FlagEvaluation, String> {
    long countByFlagKey(String flagKey);
    long countByFlagKeyAndResult(String flagKey, boolean result);
    List<FlagEvaluation> findByFlagKeyOrderByTimestampDesc(String flagKey);
    List<FlagEvaluation> findByTimestampAfter(Instant since);
    long countByTimestampAfter(Instant since);
}
