package com.ems.repository;

import com.ems.entity.mongo.EmployeeDetail;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Employee Detail Repository (Spring Data MongoDB)
 */
@Repository
public interface EmployeeDetailRepo extends MongoRepository<EmployeeDetail, String> {

    Optional<EmployeeDetail> findByEmployeeId(Long employeeId);

    void deleteByEmployeeId(Long employeeId);

    boolean existsByEmployeeId(Long employeeId);
}
