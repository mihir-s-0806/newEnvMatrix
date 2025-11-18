package com.amex.identityops.environmentmatrix.hydra.service;

import com.amex.identityops.environmentmatrix.hydra.model.EnvironmentMatrix;
import com.amex.identityops.environmentmatrix.hydra.repository.EnvironmentMatrixRepository;
import com.amex.identityops.exception.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class EnvironmentMatrixService {
    private static final Logger logger = LoggerFactory.getLogger(EnvironmentMatrixService.class);
    @Autowired
    private EnvironmentMatrixRepository environmentMatrixRepository;

//    public List<EnvironmentMatrix> getAllMatrixs() {
//        logger.info("Fetching all matrixs from repository");
//        return environmentMatrixRepository.findAll();
//    }

    public List<EnvironmentMatrix> getAllMatrixs() {
        logger.info("Fetching all matrixs from repository");
        try {
            return environmentMatrixRepository.findAll();
        } catch (Exception ex) {
            logger.error("Error fetching matrixs", ex);
            throw new InternalServerErrorException("Failed to fetch matrixs");
        }
    }

    public EnvironmentMatrix createMatrix(EnvironmentMatrix matrix) {
        logger.info("Creating matrix: {}", matrix);
        // Check for existing AIM ID
        Optional<EnvironmentMatrix> existingMatrixOpt = environmentMatrixRepository.findByAimId(matrix.getAimId());
        if (existingMatrixOpt.isPresent()) {
            String msg = "This AIMID already exists";
            logger.warn(msg);
            throw new ConflictException(msg);
        }
        // Validate the matrix
        validateMatrix(matrix);
        // Save and return
        EnvironmentMatrix savedMatrix = environmentMatrixRepository.save(matrix);
        String successMsg = String.format("Resource created with aimid = %s", savedMatrix.getAimId());
        logger.info(successMsg);
        return savedMatrix;
    }

//    public Object createMatrix(EnvironmentMatrix matrix) {
//        logger.info("Creating matrix: {}", matrix);
//        Optional<EnvironmentMatrix> existingMatrixOpt = environmentMatrixRepository.findByAimId(matrix.getAimId());
//        if (existingMatrixOpt.isPresent()) {
//            String msg = "This AIMID already exists";
//            logger.warn(msg);
//            return msg;
//        } else {
//            // Validate hostingPlatform and environmentName enums
//            if (matrix.getProjects() != null) {
//                for (EnvironmentMatrix.Project project : matrix.getProjects()) {
//                    if (project.getServices() != null) {
//                        for (EnvironmentMatrix.Service service : project.getServices()) {
//                            if (service.getHostingPlatform() == null) {
//                                String msg = "HostingPlatform is required for service: " + service.getServiceName();
//                                logger.warn(msg);
//                                return msg;
//                            }
//                            if (!EnumSet.allOf(EnvironmentMatrix.Service.HostingPlatform.class).contains(service.getHostingPlatform())) {
//                                String msg = "Invalid HostingPlatform value for service: " + service.getServiceName();
//                                logger.warn(msg);
//                                return msg;
//                            }
//                            if (service.getServiceStatus() == null) {
//                                String msg = "ServiceStatus is required for service: " + service.getServiceName();
//                                logger.warn(msg);
//                                return msg;
//                            }
//                            if (!EnumSet.allOf(EnvironmentMatrix.Service.ServiceStatus.class).contains(service.getServiceStatus())) {
//                                String msg = "Invalid ServiceStatus value for service: " + service.getServiceName();
//                                logger.warn(msg);
//                                return msg;
//                            }
//                            if (service.getApplicationDomain() == null) {
//                                String msg = "ApplicationDomain is required for service: " + service.getServiceName();
//                                logger.warn(msg);
//                                return msg;
//                            }
//                            if (!EnumSet.allOf(EnvironmentMatrix.Service.ApplicationDomain.class).contains(service.getApplicationDomain())) {
//                                String msg = "Invalid ApplicationDomain value for service: " + service.getServiceName();
//                                logger.warn(msg);
//                                return msg;
//                            }
//                            if (service.getEnvironments() != null) {
//                                for (EnvironmentMatrix.Environment environment : service.getEnvironments()) {
//                                    if (environment.getEnvironmentName() == null) {
//                                        String msg = "EnvironmentName is required for environment in service: " + service.getServiceName();
//                                        logger.warn(msg);
//                                        return msg;
//                                    }
//                                    if (!EnumSet.allOf(EnvironmentMatrix.Environment.EnvironmentName.class).contains(environment.getEnvironmentName())) {
//                                        String msg = "Invalid EnvironmentName value for environment in service: " + service.getServiceName();
//                                        logger.warn(msg);
//                                        return msg;
//                                    }
//                                }
//                            }
//                        }
//                    }
//                }
//            }
//            environmentMatrixRepository.save(matrix);
//            String successMsg = String.format(
//                "Resource created with aimid =%s", matrix.getAimId()
//            );
//            logger.info(successMsg);
//            return successMsg;
//        }
//    }

    public EnvironmentMatrix updateMatrixByAimIdOld(String aimId, EnvironmentMatrix updatedMatrix) {
        logger.info("Updating matrix by aimId: {} | Data: {}", aimId, updatedMatrix);
        Optional<EnvironmentMatrix> existingOpt = environmentMatrixRepository.findByAimId(aimId);
        if (existingOpt.isPresent()) {
            EnvironmentMatrix existing = existingOpt.get();
            // Do NOT update aimId
            // Only update non-important fields at the top level
            existing.setCustomFields(updatedMatrix.getCustomFields());
            if (updatedMatrix.getProjects() != null && existing.getProjects() != null) {
                for (int i = 0; i < existing.getProjects().size(); i++) {
                    EnvironmentMatrix.Project existingProject = existing.getProjects().get(i);
                    EnvironmentMatrix.Project updatedProject = updatedMatrix.getProjects().size() > i ? updatedMatrix.getProjects().get(i) : null;
                    if (updatedProject != null) {
                        // Do NOT update project name
                        existingProject.setCustomFields(updatedProject.getCustomFields());
                        if (updatedProject.getServices() != null && existingProject.getServices() != null) {
                            for (int j = 0; j < existingProject.getServices().size(); j++) {
                                EnvironmentMatrix.Service existingService = existingProject.getServices().get(j);
                                EnvironmentMatrix.Service updatedService = updatedProject.getServices().size() > j ? updatedProject.getServices().get(j) : null;
                                if (updatedService != null) {
                                    // Do NOT update serviceName
                                    existingService.setCustomFields(updatedService.getCustomFields());
                                    existingService.setApplicationDomain(updatedService.getApplicationDomain());
                                    existingService.setHostingPlatform(updatedService.getHostingPlatform());
                                    existingService.setServiceStatus(updatedService.getServiceStatus());
                                    if (updatedService.getEnvironments() != null && existingService.getEnvironments() != null) {
                                        for (int k = 0; k < existingService.getEnvironments().size(); k++) {
                                            EnvironmentMatrix.Environment existingEnv = existingService.getEnvironments().get(k);
                                            EnvironmentMatrix.Environment updatedEnv = updatedService.getEnvironments().size() > k ? updatedService.getEnvironments().get(k) : null;
                                            if (updatedEnv != null) {
                                                // Do NOT update environmentName
                                                existingEnv.setHydraGtm(updatedEnv.getHydraGtm());
                                                existingEnv.setCanonicalNameHydra(updatedEnv.getCanonicalNameHydra());
                                                existingEnv.setEcpGtm(updatedEnv.getEcpGtm());
                                                existingEnv.setFirewallProfile(updatedEnv.getFirewallProfile());
                                                existingEnv.setCustomFields(updatedEnv.getCustomFields());
                                                if (updatedEnv.getZones() != null && existingEnv.getZones() != null) {
                                                    for (int l = 0; l < existingEnv.getZones().size(); l++) {
                                                        EnvironmentMatrix.Zone existingZone = existingEnv.getZones().get(l);
                                                        EnvironmentMatrix.Zone updatedZone = updatedEnv.getZones().size() > l ? updatedEnv.getZones().get(l) : null;
                                                        if (updatedZone != null) {
                                                            // Do NOT update zoneName
                                                            existingZone.setVipName(updatedZone.getVipName());
                                                            existingZone.setVipIp(updatedZone.getVipIp());
                                                            existingZone.setF5Device(updatedZone.getF5Device());
                                                            existingZone.setFirewall(updatedZone.getFirewall());
                                                            existingZone.setPodCount(updatedZone.getPodCount());
                                                            existingZone.setCpu(updatedZone.getCpu());
                                                            existingZone.setMemory(updatedZone.getMemory());
                                                            existingZone.setCustomFields(updatedZone.getCustomFields());
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            logger.info("Matrix updated for aimId: {} (important keys preserved)", aimId);
            return environmentMatrixRepository.save(existing);
        } else {
            logger.warn("Matrix not found for aimId: {}", aimId);
            return null;
        }
    }

    public EnvironmentMatrix updateMatrixByAimIdProjectService(String aimId, String projectName, String serviceName, EnvironmentMatrix updatedMatrix) {
        logger.info("Updating matrix by aimId={}, project={}, serviceName={} | Data: {}", aimId, projectName, serviceName, updatedMatrix);
        List<EnvironmentMatrix> matrixs = environmentMatrixRepository.findAllByAimId(aimId);
        for (EnvironmentMatrix matrix : matrixs) {
            if (matrix.getProjects() != null) {
                for (EnvironmentMatrix.Project project : matrix.getProjects()) {
                    if (project.getProject().equals(projectName) && project.getServices() != null) {
                        for (EnvironmentMatrix.Service service : project.getServices()) {
                            if (service.getServiceName().equals(serviceName)) {
                                EnvironmentMatrix.Service updatedService = updatedMatrix.getProjects().get(0).getServices().get(0);
                                if (updatedService.getEnvironments() != null && service.getEnvironments() != null) {
                                    for (EnvironmentMatrix.Environment existingEnv : service.getEnvironments()) {
                                        for (EnvironmentMatrix.Environment newEnv : updatedService.getEnvironments()) {
                                            if (existingEnv.getEnvironmentName().equals(newEnv.getEnvironmentName())) {
                                                // Update all environment fields except environmentName
                                                existingEnv.setHydraGtm(newEnv.getHydraGtm());
                                                existingEnv.setCanonicalNameHydra(newEnv.getCanonicalNameHydra());
                                                existingEnv.setEcpGtm(newEnv.getEcpGtm());
                                                existingEnv.setFirewallProfile(newEnv.getFirewallProfile());
                                                existingEnv.setCustomFields(newEnv.getCustomFields());
                                                // removed setOtherField and getOtherFields
                                                if (newEnv.getZones() != null && existingEnv.getZones() != null) {
                                                    for (EnvironmentMatrix.Zone existingZone : existingEnv.getZones()) {
                                                        for (EnvironmentMatrix.Zone newZone : newEnv.getZones()) {
                                                            if (existingZone.getZoneName().equals(newZone.getZoneName())) {
                                                                // Update all zone fields except zoneName
                                                                existingZone.setVipName(newZone.getVipName());
                                                                existingZone.setVipIp(newZone.getVipIp());
                                                                existingZone.setF5Device(newZone.getF5Device());
                                                                existingZone.setFirewall(newZone.getFirewall());
                                                                existingZone.setPodCount(newZone.getPodCount());
                                                                existingZone.setCpu(newZone.getCpu());
                                                                existingZone.setMemory(newZone.getMemory());
                                                                existingZone.setCustomFields(newZone.getCustomFields());
                                                                // removed setOtherField and getOtherFields
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                // Update service-level fields except serviceName
                                service.setApplicationDomain(updatedService.getApplicationDomain());
                                service.setHostingPlatform(updatedService.getHostingPlatform());
                                service.setCustomFields(updatedService.getCustomFields());
                                // removed setOtherField and getOtherFields
                            }
                        }
                    }
                }
            }
        }
        // Save the updated matrix
        if (!matrixs.isEmpty()) {
            return environmentMatrixRepository.save(matrixs.get(0));
        }
        return null;
    }

//    public Object deleteMatrixByAimId(String aimId) {
//        logger.info("Deleting matrix by aimId: {}", aimId);
//        Optional<EnvironmentMatrix> matrixOpt = environmentMatrixRepository.findByAimId(aimId);
//        if (matrixOpt.isPresent()) {
//            environmentMatrixRepository.deleteByAimId(aimId);
//            String successMsg = String.format("Matrix deleted for aimId: %s", aimId);
//            logger.info(successMsg);
//            return successMsg;
//        } else {
//            String errorMsg = "This AIMID doesnot exist";
//            logger.warn(errorMsg);
//            return errorMsg;
//        }
//    }

    public ResponseEntity<String> deleteMatrixByAimId(String aimId) {
        logger.info("Deleting matrix by aimId: {}", aimId);
        try {
            // Validate input
            if (aimId == null || aimId.trim().isEmpty()) {
                throw new BadRequestException("AIMID is required");
            }
            // Check if matrix exists
            EnvironmentMatrix matrix = environmentMatrixRepository.findByAimId(aimId).orElseThrow(() -> {
                String msg = String.format("Matrix with AIMID '%s' does not exist", aimId);
                logger.error(msg);
                return new ResourceNotFoundException(msg);
            });
            logger.info("Found matrix to delete: {}", matrix);
            // Delete the matrix
            environmentMatrixRepository.deleteByAimId(aimId);
            String successMsg = String.format("Matrix deleted successfully for AIMID: %s", aimId);
            logger.info(successMsg);
            return ResponseEntity.ok(successMsg);
        } catch (ResourceNotFoundException | BadRequestException e) {
            logger.error("Error deleting matrix: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error while deleting matrix with AIMID {}: {}", aimId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to delete matrix: " + e.getMessage());
        }
    }

    public EnvironmentMatrix getMatrixByAimId(String aimId) {
        logger.info("Fetching matrix by aimId: {}", aimId);
        return environmentMatrixRepository.findByAimId(aimId)
                .orElseThrow(() -> new ResourceNotFoundException("Matrix with AIM ID '" + aimId + "' not found."));
    }

    public Object addEnvironmentToService(String aimId, String projectName, String serviceName, List<EnvironmentMatrix.Environment> newEnvironments) {
        logger.info("Adding environments to service: aimId={}, projectName={}, serviceName={}, environments={}", aimId, projectName, serviceName, newEnvironments);
        if (newEnvironments == null || newEnvironments.isEmpty()) {
            logger.warn("No environments provided for service addition");
            return "ERROR:INVALID_BODY";
        }
        EnvironmentMatrix matrix = getMatrixByAimId(aimId);
        if (matrix == null) {
            logger.warn("Matrix not found for aimId: {}", aimId);
            return "ERROR:INVENTORY_NOT_FOUND";
        }
        if (matrix.getProjects() == null) {
            logger.warn("Project not found in matrix for aimId: {}", aimId);
            return "ERROR:PROJECT_NOT_FOUND";
        }
        EnvironmentMatrix.Project foundProject = null;
        for (EnvironmentMatrix.Project project : matrix.getProjects()) {
            if (project.getProject().equals(projectName)) {
                foundProject = project;
                break;
            }
        }
        if (foundProject == null) {
            logger.warn("Project '{}' not found in matrix for aimId: {}", projectName, aimId);
            return "ERROR:PROJECT_NOT_FOUND";
        }
        if (foundProject.getServices() == null) {
            logger.warn("Service not found in project '{}' for aimId: {}", projectName, aimId);
            return "ERROR:SERVICE_NOT_FOUND";
        }
        EnvironmentMatrix.Service foundService = null;
        for (EnvironmentMatrix.Service service : foundProject.getServices()) {
            if (service.getServiceName().equals(serviceName)) {
                foundService = service;
                break;
            }
        }
        if (foundService == null) {
            logger.warn("Service '{}' not found in project '{}' for aimId: {}", serviceName, projectName, aimId);
            return "ERROR:SERVICE_NOT_FOUND";
        }
        if (foundService.getEnvironments() == null) {
            foundService.setEnvironments(new java.util.ArrayList<>());
        }
        boolean duplicateUpdated = false;
        for (EnvironmentMatrix.Environment newEnv : newEnvironments) {
            boolean found = false;
            for (EnvironmentMatrix.Environment existingEnv : foundService.getEnvironments()) {
                if (existingEnv.getEnvironmentName().equals(newEnv.getEnvironmentName())) {
                    existingEnv.setCustomFields(newEnv.getCustomFields());
                    existingEnv.setZones(newEnv.getZones());
                    duplicateUpdated = true;
                    found = true;
                    logger.info("Updated duplicate environment: {} in service: {}", newEnv.getEnvironmentName(), serviceName);
                    break;
                }
            }
            if (!found) {
                foundService.getEnvironments().add(newEnv);
                logger.info("Added new environment: {} to service: {}", newEnv.getEnvironmentName(), serviceName);
            }
        }
        updateMatrixByAimId(aimId, matrix);
        if (duplicateUpdated) {
            logger.info("Duplicate environment updated for service: {}", serviceName);
            return "SUCCESS:DUPLICATE_UPDATED";
        } else {
            logger.info("Environments added to service: {}", serviceName);
            return matrix;
        }
    }

    public Object addZoneToEnvironment(String aimId, String projectName, String serviceName, String environmentName, List<EnvironmentMatrix.Zone> newZones) {
        logger.info("Adding zones to environment: aimId={}, projectName={}, serviceName={}, environmentName={}, zones={}", aimId, projectName, serviceName, environmentName, newZones);
        if (newZones == null || newZones.isEmpty()) {
            logger.warn("No zones provided for environment addition");
            return "ERROR:INVALID_BODY";
        }
        EnvironmentMatrix matrix = getMatrixByAimId(aimId);
        if (matrix == null) {
            logger.warn("Matrix not found for aimId: {}", aimId);
            return "ERROR:INVENTORY_NOT_FOUND";
        }
        if (matrix.getProjects() == null) {
            logger.warn("Project not found in matrix for aimId: {}", aimId);
            return "ERROR:PROJECT_NOT_FOUND";
        }
        EnvironmentMatrix.Project foundProject = null;
        for (EnvironmentMatrix.Project project : matrix.getProjects()) {
            if (project.getProject().equals(projectName)) {
                foundProject = project;
                break;
            }
        }
        if (foundProject == null) {
            logger.warn("Project '{}' not found in matrix for aimId: {}", projectName, aimId);
            return "ERROR:PROJECT_NOT_FOUND";
        }
        if (foundProject.getServices() == null) {
            logger.warn("Service not found in project '{}' for aimId: {}", projectName, aimId);
            return "ERROR:SERVICE_NOT_FOUND";
        }
        EnvironmentMatrix.Service foundService = null;
        for (EnvironmentMatrix.Service service : foundProject.getServices()) {
            if (service.getServiceName().equals(serviceName)) {
                foundService = service;
                break;
            }
        }
        if (foundService == null) {
            logger.warn("Service '{}' not found in project '{}' for aimId: {}", serviceName, projectName, aimId);
            return "ERROR:SERVICE_NOT_FOUND";
        }
        if (foundService.getEnvironments() == null) {
            logger.warn("Environment not found in service '{}' for aimId: {}", serviceName, aimId);
            return "ERROR:ENVIRONMENT_NOT_FOUND";
        }
        EnvironmentMatrix.Environment foundEnv = null;
        for (EnvironmentMatrix.Environment env : foundService.getEnvironments()) {
            if (env.getEnvironmentName().equals(environmentName)) {
                foundEnv = env;
                break;
            }
        }
        if (foundEnv == null) {
            logger.warn("Environment '{}' not found in service '{}' for aimId: {}", environmentName, serviceName, aimId);
            return "ERROR:ENVIRONMENT_NOT_FOUND";
        }
        if (foundEnv.getZones() == null) {
            foundEnv.setZones(new java.util.ArrayList<>());
        }
        boolean duplicateUpdated = false;
        for (EnvironmentMatrix.Zone newZone : newZones) {
            boolean found = false;
            for (EnvironmentMatrix.Zone existingZone : foundEnv.getZones()) {
                if (existingZone.getZoneName().equals(newZone.getZoneName())) {
                    existingZone.setCustomFields(newZone.getCustomFields());
                    duplicateUpdated = true;
                    found = true;
                    logger.info("Updated duplicate zone: {} in environment: {}", newZone.getZoneName(), environmentName);
                    break;
                }
            }
            if (!found) {
                foundEnv.getZones().add(newZone);
                logger.info("Added new zone: {} to environment: {}", newZone.getZoneName(), environmentName);
            }
        }
        updateMatrixByAimId(aimId, matrix);
        if (duplicateUpdated) {
            logger.info("Duplicate zone updated in environment: {}", environmentName);
            return "SUCCESS:DUPLICATE_UPDATED";
        } else {
            logger.info("Zones added to environment: {}", environmentName);
            return matrix;
        }
    }

//    public List<Matrix.Service> getServicesByProject(String aimId, String projectName) {
//        logger.info("Fetching services by project: aimId={}, projectName={}", aimId, projectName);
//        Matrix matrix = getMatrixByAimId(aimId);
//        if (matrix != null && matrix.getProjects() != null) {
//            for (Matrix.Project project : matrix.getProjects()) {
//                if (project.getProject().equals(projectName) && project.getServices() != null) {
//                    logger.info("Services found for project: {}", projectName);
//                    return project.getServices();
//                }
//            }
//        }
//        logger.warn("No services found for project: {}", projectName);
//        return new java.util.ArrayList<>();
//    }


    public List<EnvironmentMatrix.Service> getServicesByProject(String aimId, String projectName) {
        logger.info("Fetching services by project: aimId={}, projectName={}", aimId, projectName);
        try {
            EnvironmentMatrix matrix = getMatrixByAimId(aimId);
            if (matrix != null && matrix.getProjects() != null) {
                for (EnvironmentMatrix.Project project : matrix.getProjects()) {
                    if (project.getProject().equals(projectName) && project.getServices() != null) {
                        logger.info("Services found for project: {}", projectName);
                        return project.getServices();
                    }
                }
            }
            logger.warn("No services found for project: {}", projectName);
            return new java.util.ArrayList<>();
        } catch (Exception e) {
            logger.error("Exception occurred while fetching services by project: {}", e.getMessage(), e);
            return new java.util.ArrayList<>();
        }
    }


//    public List<Matrix.Environment> getEnvironmentsByService(String aimId, String projectName, String serviceName) {
//        logger.info("Fetching environments by service: aimId={}, projectName={}, serviceName={}", aimId, projectName, serviceName);
//        Matrix matrix = getMatrixByAimId(aimId);
//        if (matrix != null && matrix.getProjects() != null) {
//            for (Matrix.Project project : matrix.getProjects()) {
//                if (project.getProject().equals(projectName) && project.getServices() != null) {
//                    for (Matrix.Service service : project.getServices()) {
//                        if (service.getServiceName().equals(serviceName) && service.getEnvironments() != null) {
//                            logger.info("Environments found for service: {}", serviceName);
//                            return service.getEnvironments();
//                        }
//                    }
//                }
//            }
//        }
//        logger.warn("No environments found for service: {}", serviceName);
//        return new java.util.ArrayList<>();
//    }

    public List<EnvironmentMatrix.Environment> getEnvironmentsByService(String aimId, String projectName, String serviceName) {
        logger.info("Fetching environments by service: aimId={}, projectName={}, serviceName={}", aimId, projectName, serviceName);
        try {
            EnvironmentMatrix matrix = getMatrixByAimId(aimId);
            if (matrix != null && matrix.getProjects() != null) {
                for (EnvironmentMatrix.Project project : matrix.getProjects()) {
                    if (project.getProject().equals(projectName) && project.getServices() != null) {
                        for (EnvironmentMatrix.Service service : project.getServices()) {
                            if (service.getServiceName().equals(serviceName) && service.getEnvironments() != null) {
                                logger.info("Environments found for service: {}", serviceName);
                                return service.getEnvironments();
                            }
                        }
                    }
                }
            }
            logger.warn("No environments found for service: {}", serviceName);
            return new java.util.ArrayList<>();
        } catch (Exception e) {
            logger.error("Exception occurred while fetching environments by service: {}", e.getMessage(), e);
            return new java.util.ArrayList<>();
        }
    }

    public EnvironmentMatrix updateEnvironment(String aimId, String projectName, String serviceName, String environmentName, EnvironmentMatrix.Environment updatedEnvironment) {
        logger.info("Updating environment: aimId={}, projectName={}, serviceName={}, environmentName={}", aimId, projectName, serviceName, environmentName);
        EnvironmentMatrix matrix = getMatrixByAimId(aimId);
        if (matrix == null) {
            logger.warn("Matrix not found for aimId: {}", aimId);
            return null;
        }
        if (matrix.getProjects() != null) {
            for (EnvironmentMatrix.Project project : matrix.getProjects()) {
                if (project.getProject().equals(projectName) && project.getServices() != null) {
                    for (EnvironmentMatrix.Service service : project.getServices()) {
                        if (service.getServiceName().equals(serviceName) && service.getEnvironments() != null) {
                            for (int i = 0; i < service.getEnvironments().size(); i++) {
                                EnvironmentMatrix.Environment env = service.getEnvironments().get(i);
                                if (env.getEnvironmentName().equals(environmentName)) {
                                    service.getEnvironments().set(i, updatedEnvironment);
                                    logger.info("Environment updated: {}", updatedEnvironment);
                                    return updateMatrixByAimId(aimId, matrix);
                                }
                            }
                        }
                    }
                }
            }
        }
        logger.warn("Environment not found for update: aimId={}, projectName={}, serviceName={}, environmentName={}", aimId, projectName, serviceName, environmentName);
        return null;
    }

//    public Matrix updateZone(String aimId, String projectName, String serviceName, String environmentName, String zoneName, Matrix.Zone updatedZone) {
//        logger.info("Updating zone: aimId={}, projectName={}, serviceName={}, environmentName={}, zoneName={}", aimId, projectName, serviceName, environmentName, zoneName);
//        try {
//            Matrix matrix = getMatrixByAimId(aimId);
//            if (matrix == null) {
//                logger.warn("Matrix not found for aimId: {}", aimId);
//                return null;
//            }
//            if (matrix.getProjects() != null) {
//                for (Matrix.Project project : matrix.getProjects()) {
//                    if (project.getProject().equals(projectName) && project.getServices() != null) {
//                        for (Matrix.Service service : project.getServices()) {
//                            if (service.getServiceName().equals(serviceName) && service.getEnvironments() != null) {
//                                for (Matrix.Environment env : service.getEnvironments()) {
//                                    if (env.getEnvironmentName().equals(environmentName) && env.getZones() != null) {
//                                        for (int i = 0; i < env.getZones().size(); i++) {
//                                            Matrix.Zone zone = env.getZones().get(i);
//                                            if (zone.getZoneName().equals(zoneName)) {
//                                                env.getZones().set(i, updatedZone);
//                                                logger.info("Zone updated: {}", updatedZone);
//                                                return updateMatrixByAimId(aimId, matrix);
//                                            }
//                                        }
//                                    }
//                                }
//                            }
//                        }
//                    }
//                }
//            }
//            logger.warn("Zone not found for update: aimId={}, projectName={}, serviceName={}, environmentName={}, zoneName={}", aimId, projectName, serviceName, environmentName, zoneName);
//            return null;
//        } catch (Exception e) {
//            logger.error("Exception occurred while updating zone: {}", e.getMessage(), e);
//            return null;
//        }
//    }

    public EnvironmentMatrix updateZone(String aimId, String projectName, String serviceName, String environmentName, String zoneName, EnvironmentMatrix.Zone updatedZone) {
        logger.info("Updating zone: aimId={}, projectName={}, serviceName={}, environmentName={}, zoneName={}", aimId, projectName, serviceName, environmentName, zoneName);
        try {
            EnvironmentMatrix matrix = getMatrixByAimId(aimId);
            if (matrix == null) {
                logger.warn("Matrix not found for aimId: {}", aimId);
                return null;
            }
            if (matrix.getProjects() == null) {
                logger.warn("Projects not found in matrix for aimId: {}", aimId);
                return null;
            }
            EnvironmentMatrix.Project foundProject = null;
            for (EnvironmentMatrix.Project project : matrix.getProjects()) {
                if (project.getProject().equals(projectName)) {
                    foundProject = project;
                    break;
                }
            }
            if (foundProject == null) {
                logger.warn("Project '{}' not found for aimId: {}", projectName, aimId);
                return null;
            }
            if (foundProject.getServices() == null) {
                logger.warn("Services not found in project '{}' for aimId: {}", projectName, aimId);
                return null;
            }
            EnvironmentMatrix.Service foundService = null;
            for (EnvironmentMatrix.Service service : foundProject.getServices()) {
                if (service.getServiceName().equals(serviceName)) {
                    foundService = service;
                    break;
                }
            }
            if (foundService == null) {
                logger.warn("Service '{}' not found in project '{}' for aimId: {}", serviceName, projectName, aimId);
                return null;
            }
            if (foundService.getEnvironments() == null) {
                logger.warn("Environments not found in service '{}' for aimId: {}", serviceName, aimId);
                return null;
            }
            EnvironmentMatrix.Environment foundEnv = null;
            for (EnvironmentMatrix.Environment env : foundService.getEnvironments()) {
                if (env.getEnvironmentName().equals(environmentName)) {
                    foundEnv = env;
                    break;
                }
            }
            if (foundEnv == null) {
                logger.warn("Environment '{}' not found in service '{}' for aimId: {}", environmentName, serviceName, aimId);
                return null;
            }
            if (foundEnv.getZones() == null) {
                logger.warn("Zones not found in environment '{}' for aimId: {}", environmentName, aimId);
                return null;
            }
            for (int i = 0; i < foundEnv.getZones().size(); i++) {
                EnvironmentMatrix.Zone zone = foundEnv.getZones().get(i);
                if (zone.getZoneName().equals(zoneName)) {
                    foundEnv.getZones().set(i, updatedZone);
                    logger.info("Zone updated: {}", updatedZone);
                    return updateMatrixByAimId(aimId, matrix);
                }
            }
            logger.warn("Zone '{}' not found in environment '{}' for aimId: {}", zoneName, environmentName, aimId);
            return null;
        } catch (Exception e) {
            logger.error("Exception occurred while updating zone: {}", e.getMessage(), e);
            return null;
        }
    }


    public List<EnvironmentMatrix> addCustomKeyValueAtAnyLevel(String aimId, String projectName, String serviceName, String environmentName, String zoneName, Map<String, String> customFields) {
        logger.info("Bulk updating custom key-value pairs at any level: aimId={}, projectName={}, serviceName={}, environmentName={}, zoneName={}, customFields={}", aimId, projectName, serviceName, environmentName, zoneName, customFields);
        List<EnvironmentMatrix> matrixs = environmentMatrixRepository.findAllByAimId(aimId);
        List<EnvironmentMatrix> updatedMatrixs = new java.util.ArrayList<>();
        for (EnvironmentMatrix matrix : matrixs) {
            boolean updated = false;
            // Matrix level
            if (projectName == null) {
                if (matrix.getCustomFields() == null) matrix.setCustomFields(new java.util.HashMap<>());
                matrix.getCustomFields().putAll(customFields);
                updated = true;
            } else if (matrix.getProjects() != null) {
                for (EnvironmentMatrix.Project project : matrix.getProjects()) {
                    if (project.getProject().equals(projectName)) {
                        if (serviceName == null) {
                            if (project.getCustomFields() == null) project.setCustomFields(new java.util.HashMap<>());
                            project.getCustomFields().putAll(customFields);
                            updated = true;
                        } else if (project.getServices() != null) {
                            for (EnvironmentMatrix.Service service : project.getServices()) {
                                if (service.getServiceName().equals(serviceName)) {
                                    if (environmentName == null) {
                                        if (service.getCustomFields() == null)
                                            service.setCustomFields(new java.util.HashMap<>());
                                        service.getCustomFields().putAll(customFields);
                                        updated = true;
                                    } else if (service.getEnvironments() != null) {
                                        for (EnvironmentMatrix.Environment env : service.getEnvironments()) {
                                            if (env.getEnvironmentName().equals(environmentName)) {
                                                if (zoneName == null) {
                                                    if (env.getCustomFields() == null)
                                                        env.setCustomFields(new java.util.HashMap<>());
                                                    env.getCustomFields().putAll(customFields);
                                                    updated = true;
                                                } else if (env.getZones() != null) {
                                                    for (EnvironmentMatrix.Zone zone : env.getZones()) {
                                                        if (zone.getZoneName().equals(zoneName)) {
                                                            if (zone.getCustomFields() == null)
                                                                zone.setCustomFields(new java.util.HashMap<>());
                                                            zone.getCustomFields().putAll(customFields);
                                                            updated = true;
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (updated) {
                environmentMatrixRepository.save(matrix);
                updatedMatrixs.add(matrix);
            }
        }
        logger.info("Bulk update completed. Updated {} matrixs.", updatedMatrixs.size());
        return updatedMatrixs;
    }

    public EnvironmentMatrix updateMatrixByAimId(String aimId, EnvironmentMatrix updatedMatrix) {
        logger.info("Updating matrix by aimId: {} | Data: {}", aimId, updatedMatrix);
        Optional<EnvironmentMatrix> existingOpt = environmentMatrixRepository.findByAimId(aimId);
        if (!existingOpt.isPresent()) {
            logger.warn("Matrix not found for aimId: {}", aimId);
            throw new ResourceNotFoundException("Matrix not found for aimId: " + aimId);
        }
        EnvironmentMatrix existing = existingOpt.get();
        // Update matrix-level fields
        //  existing.setCustomFields(updatedMatrix.getCustomFields());

        /**
         * For adding custom Field to matrix
         **/

        if (existing.getCustomFields() == null) {
            existing.setCustomFields(updatedMatrix.getCustomFields());
        } else if (!updatedMatrix.getCustomFields().equals(existing.getCustomFields())) {
            for (Map.Entry<String, String> entry : updatedMatrix.getCustomFields().entrySet()) {
                if (existing.getCustomFields().containsKey(entry.getKey())) {
                    existing.getCustomFields().replace(entry.getKey(), entry.getValue());
                } else {
                    existing.getCustomFields().put(entry.getKey(), entry.getValue());
                }
            }
        }
        if (updatedMatrix.getProjects() != null) {
            for (EnvironmentMatrix.Project updatedProject : updatedMatrix.getProjects()) {
                Optional<EnvironmentMatrix.Project> existingProjectOtp = existing.getProjects().stream()
                        .filter(p -> p.getProject().equals(updatedProject.getProject())).findFirst();
//                        .orElseThrow(() -> new ResourceNotFoundException("Project name cannot be updated or does not exist."));

                EnvironmentMatrix.Project existingProject;
                if (!existingProjectOtp.isPresent()) {
                    logger.info("Adding new project: {} to AimId: ", updatedProject.getProject(), aimId);
                    existingProject = updatedProject;
                    existing.getProjects().add(existingProject);
                } else {
                    existingProject = existingProjectOtp.get();

                    // Prevent project name update
                    if (!existingProject.getProject().equals(updatedProject.getProject())) {
                        throw new ResourceNotFoundException("Project name cannot be updated.");
                    }
                }
                //          existingProject.setCustomFields(updatedProject.getCustomFields());
                /**
                 * For adding custom Field to project
                 **/
                if (updatedProject.getCustomFields() != null) {
                    if (existingProject.getCustomFields() == null) {
                        existingProject.setCustomFields(updatedProject.getCustomFields());
                    } else if (!updatedProject.getCustomFields().equals(existingProject.getCustomFields())) {
                        for (Map.Entry<String, String> entry : updatedProject.getCustomFields().entrySet()) {
                            if (existingProject.getCustomFields().containsKey(entry.getKey())) {
                                existingProject.getCustomFields().replace(entry.getKey(), entry.getValue());
                            } else {
                                existingProject.getCustomFields().put(entry.getKey(), entry.getValue());
                            }
                        }
                    }
                }
                if (updatedProject.getServices() != null) {
                    for (EnvironmentMatrix.Service updatedService : updatedProject.getServices()) {
                        Optional<EnvironmentMatrix.Service> existingServiceOpt = existingProject.getServices().stream()
                                .filter(s -> s.getServiceName().equals(updatedService.getServiceName())).findFirst();
                        EnvironmentMatrix.Service existingService;
                        if (!existingServiceOpt.isPresent()) {
                            // Add new service to the project
                            logger.info("Adding new service: {} to project: {}", updatedService.getServiceName(), existingProject.getProject());
                            existingService = updatedService;
                            existingProject.getServices().add(existingService);
                        } else {
                            existingService = existingServiceOpt.get();
                            // Prevent service name update
                            if (!existingService.getServiceName().equals(updatedService.getServiceName())) {
                                throw new ResourceNotFoundException("Service name cannot be updated.");
                            }
                            // Update allowed service fields
                            //                      existingService.setCustomFields(updatedService.getCustomFields());
                            existingService.setApplicationDomain(updatedService.getApplicationDomain());
                            existingService.setHostingPlatform(updatedService.getHostingPlatform());
                            existingService.setServiceStatus(updatedService.getServiceStatus());

                            /**
                             * For adding custom Field to service
                             **/

                            if (updatedService.getCustomFields() != null) {
                                if (existingService.getCustomFields() == null) {
                                    existingService.setCustomFields(updatedService.getCustomFields());
                                } else if (!updatedService.getCustomFields().equals(existingService.getCustomFields())) {
                                    for (Map.Entry<String, String> entry : updatedService.getCustomFields().entrySet()) {
                                        if (existingService.getCustomFields().containsKey(entry.getKey())) {
                                            existingService.getCustomFields().replace(entry.getKey(), entry.getValue());
                                        } else {
                                            existingService.getCustomFields().put(entry.getKey(), entry.getValue());
                                        }
                                    }
                                }
                            }

                        }
                        if (updatedService.getEnvironments() != null) {
                            for (EnvironmentMatrix.Environment updatedEnv : updatedService.getEnvironments()) {
                                Optional<EnvironmentMatrix.Environment> existingEnvOpt = existingService.getEnvironments().stream()
                                        .filter(e -> e.getEnvironmentName().toString().equals(updatedEnv.getEnvironmentName().toString())).findFirst();
                                EnvironmentMatrix.Environment environment;
                                if (!existingEnvOpt.isPresent()) {
                                    // Add new environment to the service
                                    logger.info("Adding new environment: {} to service: {}", updatedEnv.getEnvironmentName(), existingService.getServiceName());
                                    environment = updatedEnv;
                                    existingService.getEnvironments().add(environment);
                                } else {
                                    environment = existingEnvOpt.get();
                                    // Update environment fields
                                    environment.setEcpGtm(updatedEnv.getEcpGtm());
                                    environment.setHydraGtm(updatedEnv.getHydraGtm());
                                    environment.setCanonicalNameHydra(updatedEnv.getCanonicalNameHydra());
                                    environment.setFirewallProfile(updatedEnv.getFirewallProfile());

                                    /**
                                     * For adding custom Field to environment
                                     **/

                                    if (updatedEnv.getCustomFields() != null) {
                                        if (environment.getCustomFields() == null) {
                                            environment.setCustomFields(updatedEnv.getCustomFields());
                                        } else if (!updatedEnv.getCustomFields().equals(environment.getCustomFields())) {
                                            for (Map.Entry<String, String> entry : updatedEnv.getCustomFields().entrySet()) {
                                                if (environment.getCustomFields().containsKey(entry.getKey())) {
                                                    environment.getCustomFields().replace(entry.getKey(), entry.getValue());
                                                } else {
                                                    environment.getCustomFields().put(entry.getKey(), entry.getValue());
                                                }
                                            }
                                        }
                                    }

                                }
                                if (updatedEnv.getZones() != null) {
                                    for (EnvironmentMatrix.Zone updatedZone : updatedEnv.getZones()) {
                                        Optional<EnvironmentMatrix.Zone> existingZoneOpt = environment.getZones().stream()
                                                .filter(z -> z.getZoneName().equals(updatedZone.getZoneName())).findFirst();
                                        if (!existingZoneOpt.isPresent()) {
                                            // Add new zone to the environment
                                            logger.info("Adding new zone: {} to environment: {}", updatedZone.getZoneName(), environment.getEnvironmentName());
                                            environment.getZones().add(updatedZone);
                                        } else {
                                            EnvironmentMatrix.Zone zone = existingZoneOpt.get();
                                            // Update zone fields
                                            zone.setMemory(updatedZone.getMemory());
                                            zone.setCpu(updatedZone.getCpu());
                                            zone.setFirewall(updatedZone.getFirewall());
                                            zone.setVipIp(updatedZone.getVipIp());
                                            zone.setPodCount(updatedZone.getPodCount());
                                            zone.setF5Device(updatedZone.getF5Device());

                                            /**
                                             * For adding custom Field to zone
                                             **/

                                            if (updatedZone.getCustomFields() != null) {
                                                if (zone.getCustomFields() == null) {
                                                    zone.setCustomFields(updatedZone.getCustomFields());
                                                } else if (!updatedZone.getCustomFields().equals(zone.getCustomFields())) {
                                                    for (Map.Entry<String, String> entry : updatedZone.getCustomFields().entrySet()) {
                                                        if (zone.getCustomFields().containsKey(entry.getKey())) {
                                                            zone.getCustomFields().replace(entry.getKey(), entry.getValue());
                                                        } else {
                                                            zone.getCustomFields().put(entry.getKey(), entry.getValue());
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        logger.info("Matrix updated for aimId: {} (important keys preserved)", aimId);
        return environmentMatrixRepository.save(existing);
    }


    public EnvironmentMatrix addProjectToMatrix(String aimId, EnvironmentMatrix.Project newProject) {
        logger.info("Adding Project to AimId '{}'", aimId);
        EnvironmentMatrix matrix = matrixIsPresent(aimId);

        // Prevent duplicate project names
        boolean exists = matrix.getProjects().stream()
                .anyMatch(p -> p.getProject().equals(newProject.getProject()));
        if (exists) {
            throw new ConflictException("Project with name '" + newProject.getProject() + "' already exists.");
        }

        matrix.getProjects().add(newProject);
        return environmentMatrixRepository.save(matrix);
    }


    public EnvironmentMatrix addServiceToProject(String aimId, String projectName, EnvironmentMatrix.Service newService) {
        logger.info("Adding service to project '{}' in matrix '{}'", projectName, aimId);

        EnvironmentMatrix matrix = matrixIsPresent(aimId);

        EnvironmentMatrix.Project project = projectIsPreset(matrix, projectName);

        //Prevent duplicate service names
        boolean exists = project.getServices().stream()
                .anyMatch(s -> s.getServiceName().equals(newService.getServiceName()));
        if (exists) {
            throw new ConflictException("Service with name '" + newService.getServiceName() + "' already exists in project");
        }

        validateService(newService);
        project.getServices().add(newService);

        EnvironmentMatrix savedMatrix = environmentMatrixRepository.save(matrix);
        logger.info("Service added to project '{}' in matrix '{}'", projectName, aimId);
        return savedMatrix;
    }


    public EnvironmentMatrix addEnvironmentToService(String aimId, String projectName, String serviceName, EnvironmentMatrix.Environment newEnvironment) {
        logger.info("Adding environment to service '{}' in project '{}' (AIMID: {})", serviceName, projectName, aimId);

        EnvironmentMatrix matrix = matrixIsPresent(aimId);

        EnvironmentMatrix.Project project = projectIsPreset(matrix, projectName);

        EnvironmentMatrix.Service service = serviceIsPresent(project, serviceName);

        // Prevent duplicate environment names
        boolean exists = service.getEnvironments().stream()
                .anyMatch(e -> e.getEnvironmentName().equals(newEnvironment.getEnvironmentName()));
        if (exists) {
            throw new ConflictException("Environment with name '" + newEnvironment.getEnvironmentName() + "' already exists in service");
        }

        validateEnvironment(newEnvironment, serviceName);
        service.getEnvironments().add(newEnvironment);

        EnvironmentMatrix savedMatrix = environmentMatrixRepository.save(matrix);
        logger.info("Environment added to service '{}' in project '{}' (AIMID: {})", serviceName, projectName, aimId);
        return savedMatrix;
    }

    public EnvironmentMatrix addZoneToEnvironment(String aimId, String projectName, String serviceName, String environmentName, EnvironmentMatrix.Zone newZone) {
        logger.info("Adding zone to environment '{}' in service '{}' (project '{}', AIMID: {})", environmentName, serviceName, projectName, aimId);

        EnvironmentMatrix matrix = environmentMatrixRepository.findByAimId(aimId)
                .orElseThrow(() -> new ResourceNotFoundException("Matrix with AIMID '" + aimId + "' not found"));

        EnvironmentMatrix.Project project = projectIsPreset(matrix, projectName);

        EnvironmentMatrix.Service service = serviceIsPresent(project, serviceName);

        EnvironmentMatrix.Environment environment = zoneIsPreset(service, environmentName);

        // Prevent duplicate zone names
        boolean exists = environment.getZones().stream()
                .anyMatch(z -> z.getZoneName().equals(newZone.getZoneName()));
        if (exists) {
            throw new ConflictException("Zone with name '" + newZone.getZoneName() + "' already exists in environment");
        }

        // Optionally validate newZone here

        environment.getZones().add(newZone);
        EnvironmentMatrix savedMatrix = environmentMatrixRepository.save(matrix);
        logger.info("Zone added to environment '{}' in service '{}' (project '{}', AIMID: {})", environmentName, serviceName, projectName, aimId);
        return savedMatrix;
    }

    public EnvironmentMatrix deleteProjectFromMatrix(String aimId, String projectName) {
        logger.info("Deleting Project from AimId '{}'", aimId);

        EnvironmentMatrix matrix = matrixIsPresent(aimId);

        boolean removed = matrix.getProjects().removeIf(p -> p.getProject().equals(projectName));
        if (!removed) {
            throw new ResourceNotFoundException("Project '" + projectName + "' not found in matrix.");
        }

        logger.info("Deleted Project from AimId '{}'", aimId);
        return environmentMatrixRepository.save(matrix);
    }


    public EnvironmentMatrix deleteServiceFromProject(String aimId, String projectName, String serviceName) {

        logger.info("Deleting service from project '{}' in matrix '{}'", projectName, aimId);

        EnvironmentMatrix matrix = matrixIsPresent(aimId);

        EnvironmentMatrix.Project project = projectIsPreset(matrix, projectName);

        boolean removed = project.getServices().removeIf(s -> s.getServiceName().equals(serviceName));
        if (!removed) {
            throw new ResourceNotFoundException("Service '" + serviceName + "' not found in project.");
        }

        logger.info("Deleted service from project '{}' in matrix '{}'", projectName, aimId);
        return environmentMatrixRepository.save(matrix);
    }


    public EnvironmentMatrix deleteEnvironmentFromService(String aimId, String projectName, String serviceName, String environmentName) {

        logger.info("Deleting environment from service '{}' in project '{}' (AIMID: {})", serviceName, projectName, aimId);

        EnvironmentMatrix matrix = matrixIsPresent(aimId);

        EnvironmentMatrix.Project project = projectIsPreset(matrix, projectName);

        EnvironmentMatrix.Service service = serviceIsPresent(project, serviceName);

        boolean removed = service.getEnvironments().removeIf(e -> e.getEnvironmentName().toString().equals(environmentName));
        if (!removed) {
            throw new ResourceNotFoundException("Environment '" + environmentName + "' not found in service.");
        }

        logger.info("Deleted environment from service '{}' in project '{}' (AIMID: {})", serviceName, projectName, aimId);
        return environmentMatrixRepository.save(matrix);
    }


    public EnvironmentMatrix deleteZoneFromEnvironment(String aimId, String projectName, String serviceName, String environmentName, String zoneName) {
        logger.info("Delete zone from environment '{}' in service '{}' (project '{}', AIMID: {})", environmentName, serviceName, projectName, aimId);

        EnvironmentMatrix matrix = matrixIsPresent(aimId);

        EnvironmentMatrix.Project project = projectIsPreset(matrix, projectName);

        EnvironmentMatrix.Service service = serviceIsPresent(project, serviceName);

        EnvironmentMatrix.Environment environment = zoneIsPreset(service, environmentName);

        boolean removed = environment.getZones().removeIf(z -> z.getZoneName().equals(zoneName));
        if (!removed) {
            throw new ResourceNotFoundException("Zone '" + zoneName + "' not found in environment.");
        }

        return environmentMatrixRepository.save(matrix);
    }

    EnvironmentMatrix matrixIsPresent(String aimId) {
        return environmentMatrixRepository.findByAimId(aimId)
                .orElseThrow(() -> new ResourceNotFoundException("Matrix with AIMID '" + aimId + "' not found"));

    }

    EnvironmentMatrix.Project projectIsPreset(EnvironmentMatrix matrix, String projectName) {
        return matrix.getProjects().stream()
                .filter(p -> p.getProject().equals(projectName))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Project '" + projectName + "' not found in matrix"));
    }

    EnvironmentMatrix.Service serviceIsPresent(EnvironmentMatrix.Project project, String serviceName) {

        return project.getServices().stream()
                .filter(s -> s.getServiceName().equals(serviceName))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Service '" + serviceName + "' not found in project"));
    }

    EnvironmentMatrix.Environment zoneIsPreset(EnvironmentMatrix.Service service, String environmentName) {
        return service.getEnvironments().stream()
                .filter(e -> e.getEnvironmentName().toString().equals(environmentName))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Environment '" + environmentName + "' not found in service"));
    }


    public long getMatrixCount() {
        return environmentMatrixRepository.count();
    }

    public long getProjectCount() {
        List<EnvironmentMatrix> matrixs = environmentMatrixRepository.findAll();
        return matrixs.stream()
                .filter(inv -> inv.getProjects() != null)
                .mapToLong(inv -> inv.getProjects().size())
                .sum();
    }

    public long getServiceCount() {
        List<EnvironmentMatrix> matrixs = environmentMatrixRepository.findAll();
        return matrixs.stream()
                .filter(inv -> inv.getProjects() != null)
                .flatMap(inv -> inv.getProjects().stream())
                .filter(project -> project.getServices() != null)
                .mapToLong(project -> project.getServices().size())
                .sum();
    }

    public boolean addCustomFieldAtAnyStage(
            String aimId,
            String projectName,
            String serviceName,
            String environmentName,
            String zoneName,
            List<Map<String, String>> customFieldsList
    ) {
        try {
            if (customFieldsList == null || customFieldsList.isEmpty()) {
                throw new ValidationException("Custom fields list cannot be null or empty.");
            }
            Map<String, String> customFields = new java.util.HashMap<>();
            for (Map<String, String> map : customFieldsList) {
                customFields.putAll(map);
            }

            EnvironmentMatrix matrix = getMatrixByAimId(aimId);
            if (matrix == null) {
                throw new ResourceNotFoundException("Matrix with AIM ID '" + aimId + "' not found.");
            }

            if (zoneName != null) {
                for (EnvironmentMatrix.Project project : matrix.getProjects()) {
                    if (project.getProject().equals(projectName)) {
                        for (EnvironmentMatrix.Service service : project.getServices()) {
                            if (service.getServiceName().equals(serviceName)) {
                                for (EnvironmentMatrix.Environment env : service.getEnvironments()) {
                                    if (env.getEnvironmentName().toString().equals(environmentName)) {
                                        for (EnvironmentMatrix.Zone zone : env.getZones()) {
                                            if (zone.getZoneName().equals(zoneName)) {
                                                if (zone.getCustomFields() == null) {
                                                    zone.setCustomFields(customFields);
                                                }
                                                for (Map.Entry<String, String> entry : customFields.entrySet()) {
                                                    if (zone.getCustomFields().containsKey(entry.getKey())) {
                                                        zone.getCustomFields().replace(entry.getKey(), entry.getValue());
                                                    } else {
                                                        zone.getCustomFields().put(entry.getKey(), entry.getValue());
                                                    }
                                                }
                                                environmentMatrixRepository.save(matrix);
                                                return true;
                                            }
                                        }
                                        throw new ResourceNotFoundException("Zone '" + zoneName + "' not found.");
                                    }
                                }
                                throw new ResourceNotFoundException("Environment '" + environmentName + "' not found.");
                            }
                        }
                        throw new ResourceNotFoundException("Service '" + serviceName + "' not found.");
                    }
                }
                throw new ResourceNotFoundException("Project '" + projectName + "' not found.");
            } else if (environmentName != null) {
                for (EnvironmentMatrix.Project project : matrix.getProjects()) {
                    if (project.getProject().equals(projectName)) {
                        for (EnvironmentMatrix.Service service : project.getServices()) {
                            if (service.getServiceName().equals(serviceName)) {
                                for (EnvironmentMatrix.Environment env : service.getEnvironments()) {
                                    if (env.getEnvironmentName().toString().equals(environmentName)) {
                                        if (env.getCustomFields() == null) {
                                            env.setCustomFields(customFields);
                                        }
                                        for (Map.Entry<String, String> entry : customFields.entrySet()) {
                                            if (env.getCustomFields().containsKey(entry.getKey())) {
                                                env.getCustomFields().replace(entry.getKey(), entry.getValue());
                                            } else {
                                                env.getCustomFields().put(entry.getKey(), entry.getValue());
                                            }
                                        }
                                        environmentMatrixRepository.save(matrix);
                                        return true;
                                    }
                                }
                                throw new ResourceNotFoundException("Environment '" + environmentName + "' not found.");
                            }
                        }
                        throw new ResourceNotFoundException("Service '" + serviceName + "' not found.");
                    }
                }
                throw new ResourceNotFoundException("Project '" + projectName + "' not found.");
            } else if (serviceName != null) {
                for (EnvironmentMatrix.Project project : matrix.getProjects()) {
                    if (project.getProject().equals(projectName)) {
                        for (EnvironmentMatrix.Service service : project.getServices()) {
                            if (service.getServiceName().equals(serviceName)) {
                                if (service.getCustomFields() == null) {
                                    service.setCustomFields(customFields);
                                }
                                for (Map.Entry<String, String> entry : customFields.entrySet()) {
                                    if (service.getCustomFields().containsKey(entry.getKey())) {
                                        service.getCustomFields().replace(entry.getKey(), entry.getValue());
                                    } else {
                                        service.getCustomFields().put(entry.getKey(), entry.getValue());
                                    }
                                }
                                environmentMatrixRepository.save(matrix);
                                return true;
                            }
                        }
                        throw new ResourceNotFoundException("Service '" + serviceName + "' not found.");
                    }
                }
                throw new ResourceNotFoundException("Project '" + projectName + "' not found.");
            } else if (projectName != null) {
                for (EnvironmentMatrix.Project project : matrix.getProjects()) {
                    if (project.getProject().equals(projectName)) {
                        if (project.getCustomFields() == null) {
                            project.setCustomFields(customFields);
                        }
                        for (Map.Entry<String, String> entry : customFields.entrySet()) {
                            if (project.getCustomFields().containsKey(entry.getKey())) {
                                project.getCustomFields().replace(entry.getKey(), entry.getValue());
                            } else {
                                project.getCustomFields().put(entry.getKey(), entry.getValue());
                            }
                        }
                        environmentMatrixRepository.save(matrix);
                        return true;
                    }
                }
                throw new ResourceNotFoundException("Project '" + projectName + "' not found.");
            } else {
                if (matrix.getCustomFields() == null) {
                    matrix.setCustomFields(customFields);
                }
                for (Map.Entry<String, String> entry : customFields.entrySet()) {
                    if (matrix.getCustomFields().containsKey(entry.getKey())) {
                        matrix.getCustomFields().replace(entry.getKey(), entry.getValue());
                    } else {
                        matrix.getCustomFields().put(entry.getKey(), entry.getValue());
                    }
                }
                environmentMatrixRepository.save(matrix);
                return true;
            }
        } catch (ResourceNotFoundException | ValidationException e) {
            logger.warn("Exception in addCustomFieldAtAnyStage: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected exception in addCustomFieldAtAnyStage: {}", e.getMessage(), e);
            throw new RuntimeException("Internal server error while adding custom field.", e);
        }
    }

    public EnvironmentMatrix deleteCustomFieldsAtAnyStage(
            String aimId,
            String projectName,
            String serviceName,
            String environmentName,
            String zoneName,
            List<String> keysToDelete
    ) {
        if (keysToDelete == null || keysToDelete.isEmpty()) {
            throw new ValidationException("Custom field keys to delete cannot be null or empty.");
        }
        EnvironmentMatrix matrix = getMatrixByAimId(aimId);
        if (matrix == null) {
            throw new ResourceNotFoundException("Matrix with AIM ID '" + aimId + "' not found.");
        }

        if (zoneName != null) {
            for (EnvironmentMatrix.Project project : matrix.getProjects()) {
                if (project.getProject().equals(projectName)) {
                    for (EnvironmentMatrix.Service service : project.getServices()) {
                        if (service.getServiceName().equals(serviceName)) {
                            for (EnvironmentMatrix.Environment env : service.getEnvironments()) {
                                if (env.getEnvironmentName().toString().equals(environmentName)) {
                                    for (EnvironmentMatrix.Zone zone : env.getZones()) {
                                        if (zone.getZoneName().equals(zoneName)) {
                                            if (zone.getCustomFields() != null) {
                                                keysToDelete.forEach(zone.getCustomFields()::remove);
                                            }
                                            environmentMatrixRepository.save(matrix);
                                            return matrix;
                                        }
                                    }
                                    throw new ResourceNotFoundException("Zone '" + zoneName + "' not found.");
                                }
                            }
                            throw new ResourceNotFoundException("Environment '" + environmentName + "' not found.");
                        }
                    }
                    throw new ResourceNotFoundException("Service '" + serviceName + "' not found.");
                }
            }
            throw new ResourceNotFoundException("Project '" + projectName + "' not found.");
        } else if (environmentName != null) {
            for (EnvironmentMatrix.Project project : matrix.getProjects()) {
                if (project.getProject().equals(projectName)) {
                    for (EnvironmentMatrix.Service service : project.getServices()) {
                        if (service.getServiceName().equals(serviceName)) {
                            for (EnvironmentMatrix.Environment env : service.getEnvironments()) {
                                if (env.getEnvironmentName().toString().equals(environmentName)) {
                                    if (env.getCustomFields() != null) {
                                        keysToDelete.forEach(env.getCustomFields()::remove);
                                    }
                                    environmentMatrixRepository.save(matrix);
                                    return matrix;
                                }
                            }
                            throw new ResourceNotFoundException("Environment '" + environmentName + "' not found.");
                        }
                    }
                    throw new ResourceNotFoundException("Service '" + serviceName + "' not found.");
                }
            }
            throw new ResourceNotFoundException("Project '" + projectName + "' not found.");
        } else if (serviceName != null) {
            for (EnvironmentMatrix.Project project : matrix.getProjects()) {
                if (project.getProject().equals(projectName)) {
                    for (EnvironmentMatrix.Service service : project.getServices()) {
                        if (service.getServiceName().equals(serviceName)) {
                            if (service.getCustomFields() != null) {
                                keysToDelete.forEach(service.getCustomFields()::remove);
                            }
                            environmentMatrixRepository.save(matrix);
                            return matrix;
                        }
                    }
                    throw new ResourceNotFoundException("Service '" + serviceName + "' not found.");
                }
            }
            throw new ResourceNotFoundException("Project '" + projectName + "' not found.");
        } else if (projectName != null) {
            for (EnvironmentMatrix.Project project : matrix.getProjects()) {
                if (project.getProject().equals(projectName)) {
                    if (project.getCustomFields() != null) {
                        keysToDelete.forEach(project.getCustomFields()::remove);
                    }
                    environmentMatrixRepository.save(matrix);
                    return matrix;
                }
            }
            throw new ResourceNotFoundException("Project '" + projectName + "' not found.");
        } else {
            if (matrix.getCustomFields() != null) {
                keysToDelete.forEach(matrix.getCustomFields()::remove);
            }
            environmentMatrixRepository.save(matrix);
            return matrix;
        }
    }


//    public boolean addCustomFieldAtAnyStage(
//            String aimId,
//            String projectName,
//            String serviceName,
//            String environmentName,
//            String zoneName,
//            List<Map<String, String>> customFieldsList
//    ) {
//        try {
//            if (customFieldsList == null || customFieldsList.isEmpty()) {
//                throw new ValidationException("Custom fields list cannot be null or empty.");
//            }
//            Map<String, String> customFields = new java.util.HashMap<>();
//            for (Map<String, String> map : customFieldsList) {
//                customFields.putAll(map);
//            }
//
//            EnvironmentMatrix matrix = getMatrixByAimId(aimId);
//            if (matrix == null) {
//                throw new ResourceNotFoundException("Matrix with AIM ID '" + aimId + "' not found.");
//            }
//
////            if (customFields == null || customFields.isEmpty()) {
////                throw new ValidationException("Custom fields map cannot be null or empty.");
////            }
//
//            if (projectName == null) {
//                if (matrix.getCustomFields() == null) {
//                    matrix.setCustomFields(customFields);
//                    environmentMatrixRepository.save(matrix);
//                    return true;
//                }
////                matrix.getCustomFields().putAll(customFields);
//                for (Map.Entry<String, String> entry : customFields.entrySet()) {
//                    if (!matrix.getCustomFields().containsKey(entry.getKey())) {
//                        matrix.getCustomFields().put(entry.getKey(), entry.getValue());
//                    }
//                }
//                environmentMatrixRepository.save(matrix);
//                return true;
//            }
//
//            for (EnvironmentMatrix.Project project : matrix.getProjects()) {
//                if (project.getProject().equals(projectName)) {
//                    if (serviceName == null) {
//                        if (project.getCustomFields() == null) {
//                            project.setCustomFields(customFields);
//                            environmentMatrixRepository.save(matrix);
//                            return true;
//                        }
//                        for (Map.Entry<String, String> entry : customFields.entrySet()) {
//                            if (!project.getCustomFields().containsKey(entry.getKey())) {
//                                project.getCustomFields().put(entry.getKey(), entry.getValue());
//                            }
//                        }
//
//                        environmentMatrixRepository.save(matrix);
//                        return true;
//                    }
//                    for (EnvironmentMatrix.Service service : project.getServices()) {
//                        if (service.getServiceName().equals(serviceName)) {
//                            if (environmentName == null) {
//                                if (service.getCustomFields() == null) {
//                                    service.setCustomFields(customFields);
//                                    environmentMatrixRepository.save(matrix);
//                                    return true;
//                                }
//                                for (Map.Entry<String, String> entry : customFields.entrySet()) {
//                                    if (!service.getCustomFields().containsKey(entry.getKey())) {
//                                        service.getCustomFields().put(entry.getKey(), entry.getValue());
//                                    }
//                                }
//                                environmentMatrixRepository.save(matrix);
//                                return true;
//                            }
//                            for (EnvironmentMatrix.Environment env : service.getEnvironments()) {
//                                if (env.getEnvironmentName().toString().equals(environmentName)) {
//                                    if (zoneName == null) {
//                                        if (env.getCustomFields() == null) {
//                                            env.setCustomFields(customFields);
//                                            environmentMatrixRepository.save(matrix);
//                                            return true;
//                                        }
//                                        for (Map.Entry<String, String> entry : customFields.entrySet()) {
//                                            if (!env.getCustomFields().containsKey(entry.getKey())) {
//                                                env.getCustomFields().put(entry.getKey(), entry.getValue());
//                                            }
//                                        }
//                                        environmentMatrixRepository.save(matrix);
//                                        return true;
//                                    }
//                                    for (EnvironmentMatrix.Zone zone : env.getZones()) {
//                                        if (zone.getZoneName().equals(zoneName)) {
//                                            if (zone.getCustomFields() == null) {
//                                                zone.setCustomFields(customFields);
//                                                environmentMatrixRepository.save(matrix);
//                                                return true;
//                                            }
//                                            for (Map.Entry<String, String> entry : customFields.entrySet()) {
//                                                if (!zone.getCustomFields().containsKey(entry.getKey())) {
//                                                    zone.getCustomFields().put(entry.getKey(), entry.getValue());
//                                                }
//                                            }
//                                            environmentMatrixRepository.save(matrix);
//                                            return true;
//                                        }
//                                    }
//                                    throw new ResourceNotFoundException("Zone '" + zoneName + "' not found.");
//                                }
//                            }
//                            throw new ResourceNotFoundException("Environment '" + environmentName + "' not found.");
//                        }
//                    }
//                    throw new ResourceNotFoundException("Service '" + serviceName + "' not found.");
//                }
//            }
//            throw new ResourceNotFoundException("Project '" + projectName + "' not found.");
//        } catch (ResourceNotFoundException | ValidationException e) {
//            logger.warn("Exception in addCustomFieldAtAnyStage: {}", e.getMessage());
//            throw e;
//        } catch (Exception e) {
//            logger.error("Unexpected exception in addCustomFieldAtAnyStage: {}", e.getMessage(), e);
//            throw new RuntimeException("Internal server error while adding custom field.", e);
//        }
//    }


    /**
     * Validates a service for required fields and enum values.
     *
     * @param service The service to validate.
     * @throws ValidationException If validation fails.
     */
    private void validateService(EnvironmentMatrix.Service service) {
        // HostingPlatform
        if (service.getHostingPlatform() == null) {
            throwValidationException("HostingPlatform is required for service: " + service.getServiceName());
        }
        if (!isValidEnum(service.getHostingPlatform(), EnvironmentMatrix.Service.HostingPlatform.class)) {
            throwValidationException("Invalid HostingPlatform value for service: " + service.getServiceName());
        }
        // ServiceStatus
        if (service.getServiceStatus() == null) {
            throwValidationException("ServiceStatus is required for service: " + service.getServiceName());
        }
        if (!isValidEnum(service.getServiceStatus(), EnvironmentMatrix.Service.ServiceStatus.class)) {
            throwValidationException("Invalid ServiceStatus value for service: " + service.getServiceName());
        }
        // ApplicationDomain
        if (service.getApplicationDomain() == null) {
            throwValidationException("ApplicationDomain is required for service: " + service.getServiceName());
        }
        if (!isValidEnum(service.getApplicationDomain(), EnvironmentMatrix.Service.ApplicationDomain.class)) {
            throwValidationException("Invalid ApplicationDomain value for service: " + service.getServiceName());
        }
    }

    /**
     * Validates an environment for required fields and enum values.
     *
     * @param environment The environment to validate.
     * @param serviceName The name of the parent service (for error context).
     * @throws ValidationException If validation fails.
     */
    private void validateEnvironment(EnvironmentMatrix.Environment environment, String serviceName) {
        if (environment.getEnvironmentName() == null) {
            throwValidationException("EnvironmentName is required for environment in service: " + serviceName);
        }
        if (!isValidEnum(environment.getEnvironmentName(), EnvironmentMatrix.Environment.EnvironmentName.class)) {
            throwValidationException("Invalid EnvironmentName value for environment in service: " + serviceName);
        }
    }

    private void validateMatrix(EnvironmentMatrix matrix) {
        if (matrix.getProjects() != null) {
            matrix.getProjects().forEach(project -> {
                if (project.getCustomFields() != null) {

                }
                if (project.getServices() != null) {
                    project.getServices().forEach(service -> {
                        validateService(service);
                        if (service.getEnvironments() != null) {
                            service.getEnvironments().forEach(environment -> validateEnvironment(environment, service.getServiceName()));
                        }
                    });
                }
            });
        }
    }

    /**
     * Checks if an enum value is valid within its enum class.
     *
     * @param value     The enum value to check.
     * @param enumClass The enum class.
     * @return True if valid, false otherwise.
     */
    private <T extends Enum<T>> boolean isValidEnum(T value, Class<T> enumClass) {
        return EnumSet.allOf(enumClass).contains(value);
    }

    /**
     * Helper to throw a ValidationException with logging.
     *
     * @param message The error message.
     */
    private void throwValidationException(String message) {
        logger.warn(message);
        throw new ValidationException(message);
    }


}
