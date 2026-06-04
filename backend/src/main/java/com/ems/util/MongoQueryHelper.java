package com.ems.util;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Helper for MongoDB aggregation queries used by Dashboard.
 */
@Component
public class MongoQueryHelper {

    private final MongoTemplate mongoTemplate;

    public MongoQueryHelper(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    /**
     * Execute an aggregation pipeline and return results as a list of maps.
     */
    public List<Map> aggregate(String collection, Aggregation aggregation) {
        AggregationResults<Map> results = mongoTemplate.aggregate(
                aggregation, collection, Map.class);
        return results.getMappedResults();
    }
}
