package com.amex.identityops.environmentmatrix.hydra.repository;

import com.amex.identityops.environmentmatrix.hydra.model.EnvironmentMatrix;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

public interface EnvironmentMatrixRepository extends MongoRepository<EnvironmentMatrix, String> {
    Optional<EnvironmentMatrix> findByAimId(String aimId);

    void deleteByAimId(String aimId);

    List<EnvironmentMatrix> findAllByAimId(String aimId);

    @Query(value = "{ 'aimId': ?0, 'projects': { $elemMatch: { 'project': ?1, 'services': { $elemMatch: { 'serviceName': ?2 } } } } }", delete = true)
    void deleteByAimIdAndProjectAndServiceName(String aimId, String project, String serviceName);

    @Query(value = "{ 'aimId': ?0, 'projects': { $elemMatch: { 'project': ?1, 'services': { $elemMatch: { 'serviceName': ?2 } } } } }")
    List<EnvironmentMatrix> findByAimIdAndProjectAndServiceName(String aimId, String project, String serviceName);
}
