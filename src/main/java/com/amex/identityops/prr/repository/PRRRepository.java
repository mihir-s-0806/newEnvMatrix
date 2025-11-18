package com.amex.identityops.prr.repository;

import com.amex.identityops.prr.model.PRR;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PRRRepository extends MongoRepository<PRR, String> {
    Optional<PRR> findByAimId(String aimId);

    void deleteByAimId(String aimId);
}
