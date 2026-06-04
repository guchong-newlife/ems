package com.ems.repository;

import com.ems.entity.mongo.SalaryRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Salary Record Repository (Spring Data MongoDB)
 */
@Repository
public interface SalaryRecordRepo extends MongoRepository<SalaryRecord, String> {

    Page<SalaryRecord> findByEmployeeIdOrderByEffectiveDateDesc(Long employeeId, Pageable pageable);

    Optional<SalaryRecord> findTopByEmployeeIdOrderByEffectiveDateDesc(Long employeeId);
}
