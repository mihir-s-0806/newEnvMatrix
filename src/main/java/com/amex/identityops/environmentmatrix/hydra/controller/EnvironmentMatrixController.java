package com.amex.identityops.environmentmatrix.hydra.controller;

import com.amex.identityops.environmentmatrix.hydra.model.EnvironmentMatrix;
import com.amex.identityops.environmentmatrix.hydra.service.EnvironmentMatrixService;
import com.amex.identityops.exception.ResourceNotFoundException;
import com.amex.identityops.exception.ValidationException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "${ENV_MATRIX_UI}")
@RestController
@RequestMapping("/api/environmentmatrix")
@Tag(name= "Environment Matrix API")
public class EnvironmentMatrixController {
    private static final Logger logger = LoggerFactory.getLogger(EnvironmentMatrixController.class);
    @Autowired
    private EnvironmentMatrixService environmentMatrixService;

    //Get all Matrixs

    @GetMapping
    @Operation(summary = "Get all EnvironmentMatrix data in database", description = "Retrieve a list of all matrixs in the system")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful retrieval of all matrices"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<EnvironmentMatrix>> getAllMatrices() {
        List<EnvironmentMatrix> matrices = environmentMatrixService.getAllMatrixs();
        logger.info("Fetching all matrixs, count: {}", matrices.size());
        return ResponseEntity.ok(matrices);
    }
//    public List<EnvironmentMatrix> getEnvironmentMatrices() {
//        logger.info("Fetching all matrixs");
//        return environmentMatrixService.getAllMatrixs();
//    }


    //Get count of AIM Ids present
    @GetMapping("/count")
    @Operation(
            summary = "Get AIM ID count",
            description = "Get the total number of AIM IDs present in the matrix."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful retrieval of AIM ID count"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Long> getMatrixCount() {
        long count = environmentMatrixService.getMatrixCount();
        return ResponseEntity.ok(count);
    }

    //Get count of Projects present
    @GetMapping("/projectCount")
    @Operation(
            summary = "Get Project count",
            description = "Get the total number of projects present in the matrix."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful retrieval of project count"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Long> getProjectCount() {
        long count = environmentMatrixService.getProjectCount();
        return ResponseEntity.ok(count);
    }

    //Get count of Services  present
    @GetMapping("/serviceCount")
    @Operation(
            summary = "Get Service count",
            description = "Get the total number of services present in the matrix."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful retrieval of service count"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Long> getServiceCount() {
        long count = environmentMatrixService.getServiceCount();
        return ResponseEntity.ok(count);
    }

    //Create Matrix
    @PostMapping
    @Operation(
            summary = "Create Matrix",
            description = "Create a new EnvironmentMatrix matrix record."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Matrix created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "404", description = "Matrix not found"),
            @ApiResponse(responseCode = "409", description = "Conflict"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public EnvironmentMatrix createNewMatrix(@Valid @RequestBody EnvironmentMatrix matrix) {
        logger.info("Creating matrix: {}", matrix);
        return environmentMatrixService.createMatrix(matrix);

    }
//    public ResponseEntity<Object> createMatrix(@RequestBody EnvironmentMatrix matrix) {
//        logger.info("Creating matrix: {}", matrix);
//        Object result = environmentMatrixService.createMatrix(matrix);
//        if (result instanceof String) {
//            String msg = (String) result;
//            if (msg.startsWith("Resource created with aimid")) {
//                return ResponseEntity.status(201).body(msg);
//            } else {
//                return ResponseEntity.status(409).body(msg);
//            }
//        }
//        // Fallback: should not happen
//        return ResponseEntity.status(500).body("Unexpected response");
//    }

    //Update Matrix based on AIM Id, Project, and Service Name
    //updateMatrixByAimIdProjectService method should update everything other than aimId, project, serviceName, environmentname, zonename
    @PutMapping("/aimId/{aimId}/project/{projectName}/service/{serviceName}")
    @Operation(
            summary = "Update Matrix by AIM ID, Project, and Service Name",
            description = "Update an existing EnvironmentMatrix record except for aimId, project, serviceName, environmentName, and zoneName."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matrix updated successfully"),
            @ApiResponse(responseCode = "404", description = "Matrix not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public EnvironmentMatrix updateInventorEnvironmentMatrix(
            @Parameter(name = "aimId", description = "AIM ID of the matrix") @PathVariable String aimId,
            @Parameter(name = "projectName", description = "Name of the project") @PathVariable String projectName,
            @Parameter(name = "serviceName", description = "Name of the service") @PathVariable String serviceName,
            @RequestBody EnvironmentMatrix matrix) {
        logger.info("Updating matrix with aimId: {}, project: {}, serviceName: {} | Data: {}", aimId, projectName, serviceName, matrix);
        return environmentMatrixService.updateMatrixByAimIdProjectService(aimId, projectName, serviceName, matrix);
    }

    //Delete Matrix by AIM ID
    @DeleteMapping("/aimId/{aimId}")
    @Operation(
            summary = "Delete Matrix by AIM ID",
            description = "Delete an EnvironmentMatrix record by its AIM ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matrix deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Matrix not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<String> deleteMatrixByAimId(@Parameter(name = "aimId", description = "AIM ID of the matrix") @PathVariable String aimId) {
        logger.info("Received request to delete matrix with AIMID: {}", aimId);
        ResponseEntity<String> response = environmentMatrixService.deleteMatrixByAimId(aimId);
        if (response.getStatusCode().is2xxSuccessful()) {
            logger.info("Matrix deleted successfully with AIMID: {}", aimId);
            return response;
        } else if (response.getStatusCode().is4xxClientError()) {
            logger.warn("Matrix not found with AIMID: {}", aimId);
            throw new ResourceNotFoundException("Matrix with AIMID '" + aimId + "' not found.");
        } else {
            return response;
        }
    }
//        logger.info("Deleting matrix with aimId: {}", aimId);
//        Object result = environmentMatrixService.deleteMatrixByAimId(aimId);
//        if (result instanceof String) {
//            String msg = (String) result;
//            if (msg.startsWith("Matrix deleted for aimId")) {
//                return ResponseEntity.ok(msg);
//            } else if (msg.equals("This AIMID doesnot exist")) {
//                return ResponseEntity.status(404).body(msg);
//            }
//        }
//        // Fallback: should not happen
//        return ResponseEntity.status(500).body("Unexpected response");
//    }

    //Get Matrixs by AIM Id
//    @GetMapping("/aimId/{aimId}")
//    public Matrix getMatrixByAimId(@PathVariable String aimId) {
//        logger.info("Fetching matrix with aimId: {}", aimId);
//        return matrixService.getMatrixByAimId(aimId);
//    }

    @GetMapping("/aimId/{aimId}")
    @Operation(
            summary = "Get Matrix by AIM ID",
            description = "Retrieve an EnvironmentMatrix record by its AIM ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matrix retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Matrix not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Object> getMatrixByAimId(@Parameter(name = "aimId", description = "AIM ID of the matrix") @PathVariable String aimId) {
        logger.info("Fetching matrix with aimId: {}", aimId);
        Object matrix = environmentMatrixService.getMatrixByAimId(aimId);
        if (matrix != null) {
            return ResponseEntity.ok(matrix);
        } else {
            throw new ResourceNotFoundException("Matrix with AIM ID '" + aimId + "' not found.");
        }
    }


    //Add list of Environments to a Service within a Project in an Matrix identified by AIM ID
    @PatchMapping("/aimId/{aimId}/project/{projectName}/service/{serviceName}/environment")
    @Operation(
            summary = "Add Environments to Service",
            description = "Add a list of environments to a service within a project in an matrix identified by AIM ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Environments added successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "404", description = "Environment not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<?> addEnvironmentToService(
            @Parameter(name = "aimId", description = "AIM ID of the matrix") @PathVariable String aimId,
            @Parameter(name = "projectName", description = "Name of the project") @PathVariable String projectName,
            @Parameter(name = "serviceName", description = "Name of the service") @PathVariable String serviceName,
            @RequestBody List<EnvironmentMatrix.Environment> newEnvironments
    ) {
        logger.info("Adding environments to service: aimId={}, projectName={}, serviceName={}, environments={}", aimId, projectName, serviceName, newEnvironments);
        try {
            Object result = environmentMatrixService.addEnvironmentToService(aimId, projectName, serviceName, newEnvironments);
            if (result instanceof String) {
                return switch ((String) result) {
                    case "ERROR:INVALID_BODY" ->
                            ResponseEntity.badRequest().body("Request body must contain a non-empty list of environments.");
                    case "ERROR:INVENTORY_NOT_FOUND" ->
                            ResponseEntity.status(404).body("Matrix with aimId '" + aimId + "' not found.");
                    case "ERROR:PROJECT_NOT_FOUND" ->
                            ResponseEntity.status(404).body("Project '" + projectName + "' not found in matrix.");
                    case "ERROR:SERVICE_NOT_FOUND" ->
                            ResponseEntity.status(404).body("Service '" + serviceName + "' not found in project.");
                    case "SUCCESS:DUPLICATE_UPDATED" ->
                            ResponseEntity.ok("Duplicate environmentName, values are updated");
                    default -> ResponseEntity.status(500).body("Unknown error occurred.");
                };
            }
            return ResponseEntity.ok(result);
        } catch (Exception ex) {
            logger.error("Error adding environments to service: {}", ex.getMessage(), ex);
            return ResponseEntity.status(500).body("Internal server error: " + ex.getMessage());
        }
    }

    //Add list of Zones to an Environment within a Service within a Project in an Matrix identified by AIM ID
    @PatchMapping("/aimId/{aimId}/project/{projectName}/service/{serviceName}/environment/{environmentName}/zone")
    @Operation(
            summary = "Add Zones to Environment",
            description = "Add a list of zones to an environment within a service and project in an matrix identified by AIM ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Zones added successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "404", description = "Zone not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<?> addZoneToEnvironment(
            @Parameter(name = "aimId", description = "AIM ID of the matrix") @PathVariable String aimId,
            @Parameter(name = "projectName", description = "Name of the project") @PathVariable String projectName,
            @Parameter(name = "serviceName", description = "Name of the service") @PathVariable String serviceName,
            @Parameter(name = "environmentName", description = "Name of the environment") @PathVariable String environmentName,
            @RequestBody List<EnvironmentMatrix.Zone> newZones
    ) {
        logger.info("Adding zones to environment: aimId={}, projectName={}, serviceName={}, environmentName={}, zones={}", aimId, projectName, serviceName, environmentName, newZones);
        try {
            Object result = environmentMatrixService.addZoneToEnvironment(aimId, projectName, serviceName, environmentName, newZones);
            if (result instanceof String) {
                return switch ((String) result) {
                    case "ERROR:INVALID_BODY" ->
                            ResponseEntity.badRequest().body("Request body must contain a non-empty list of zones.");
                    case "ERROR:INVENTORY_NOT_FOUND" ->
                            ResponseEntity.status(404).body("Matrix with aimId '" + aimId + "' not found.");
                    case "ERROR:PROJECT_NOT_FOUND" ->
                            ResponseEntity.status(404).body("Project '" + projectName + "' not found in matrix.");
                    case "ERROR:SERVICE_NOT_FOUND" ->
                            ResponseEntity.status(404).body("Service '" + serviceName + "' not found in project.");
                    case "ERROR:ENVIRONMENT_NOT_FOUND" ->
                            ResponseEntity.status(404).body("Environment '" + environmentName + "' not found in service.");
                    case "SUCCESS:DUPLICATE_UPDATED" -> ResponseEntity.ok("Duplicate zoneName, values are updated");
                    default -> ResponseEntity.status(500).body("Unknown error occurred.");
                };
            }
            return ResponseEntity.ok(result);
        } catch (Exception ex) {
            logger.error("Error adding zones to environment: {}", ex.getMessage(), ex);
            return ResponseEntity.status(500).body("Internal server error: " + ex.getMessage());
        }
    }


    //Retrive list of Services by Project Name within an Matrix identified by AIM ID
//    @GetMapping("/aimId/{aimId}/project/{projectName}/services")
//    public List<Matrix.Service> getServicesByProject(
//            @PathVariable String aimId,
//            @PathVariable String projectName
//    ) {
//        logger.info("Fetching services for project: aimId={}, projectName={}", aimId, projectName);
//        return matrixService.getServicesByProject(aimId, projectName);
//    }

    @GetMapping("/aimId/{aimId}/project/{projectName}/service")
    @Operation(
            summary = "Get Services by Project",
            description = "Retrieve a list of services by project name within an matrix identified by AIM ID."
    )@ApiResponses({
            @ApiResponse(responseCode = "200", description = "Services retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "No services found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<?> getServicesByProject(
            @Parameter(name = "aimId", description = "AIM ID of the matrix") @PathVariable String aimId,
            @Parameter(name = "projectName", description = "Name of the project") @PathVariable String projectName
    ) {
        logger.info("Fetching services for project: aimId={}, projectName={}", aimId, projectName);
        List<EnvironmentMatrix.Service> services = environmentMatrixService.getServicesByProject(aimId, projectName);
        if (services == null || services.isEmpty()) {
            return ResponseEntity.status(404).body("No services found for the given project ="+projectName+" and AIM ID ="+aimId);
        }
        return ResponseEntity.ok(services);
    }


    //Retrive list of Environments by Service Name within a Project in an Matrix identified by AIM ID
//    @GetMapping("/aimId/{aimId}/project/{projectName}/service/{serviceName}/environments")
//    public List<Matrix.Environment> getEnvironmentsByService(
//            @PathVariable String aimId,
//            @PathVariable String projectName,
//            @PathVariable String serviceName
//    ) {
//        logger.info("Fetching environments for service: aimId={}, projectName={}, serviceName={}", aimId, projectName, serviceName);
//        return matrixService.getEnvironmentsByService(aimId, projectName, serviceName);
//    }

    @GetMapping("/aimId/{aimId}/project/{projectName}/service/{serviceName}/environment")
    @Operation(
            summary = "Get Environments by Service",
            description = "Retrieve a list of environments by service name within a project in an matrix identified by AIM ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Environments retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "No environments found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<?> getEnvironmentsByService(
            @Parameter(name = "aimId", description = "AIM ID of the matrix") @PathVariable String aimId,
            @Parameter(name = "projectName", description = "Name of the project") @PathVariable String projectName,
            @Parameter(name = "serviceName", description = "Name of the service") @PathVariable String serviceName
    ) {
        logger.info("Fetching environments for service: aimId={}, projectName={}, serviceName={}", aimId, projectName, serviceName);
        List<EnvironmentMatrix.Environment> environments = environmentMatrixService.getEnvironmentsByService(aimId, projectName, serviceName);
        if (environments == null || environments.isEmpty()) {
            return ResponseEntity.status(404).body("No environments found for the given service ="+serviceName+" in project ="+projectName+" and AIM ID ="+aimId);
        }
        return ResponseEntity.ok(environments);
    }

    //Update Environment by Environment Name within a Service within a Project in an Matrix identified by AIM ID
    @PutMapping("/aimId/{aimId}/project/{projectName}/service/{serviceName}/environment/{environmentName}")
    @Operation(
            summary = "Update Environment",
            description = "Update an environment by environment name within a service and project in an matrix identified by AIM ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Environment updated successfully"),
            @ApiResponse(responseCode = "404", description = "Environment not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public EnvironmentMatrix updateEnvironment(
            @Parameter(name = "aimId", description = "AIM ID of the matrix") @PathVariable String aimId,
            @Parameter(name = "projectName", description = "Name of the project") @PathVariable String projectName,
            @Parameter(name = "serviceName", description = "Name of the service") @PathVariable String serviceName,
            @Parameter(name = "environmentName", description = "Name of the environment") @PathVariable String environmentName,
            @RequestBody EnvironmentMatrix.Environment updatedEnvironment
    ) {
        logger.info("Updating environment: aimId={}, projectName={}, serviceName={}, environmentName={}, data={}", aimId, projectName, serviceName, environmentName, updatedEnvironment);
        return environmentMatrixService.updateEnvironment(aimId, projectName, serviceName, environmentName, updatedEnvironment);
    }

    //Update Zone based on Zone Name within an Environment within a Service within a Project in an Matrix identified by AIM ID
//    @PutMapping("/aimId/{aimId}/project/{projectName}/service/{serviceName}/environment/{environmentName}/zone/{zoneName}")
//    public Matrix updateZone(
//            @PathVariable String aimId,
//            @PathVariable String projectName,
//            @PathVariable String serviceName,
//            @PathVariable String environmentName,
//            @PathVariable String zoneName,
//            @RequestBody Matrix.Zone updatedZone
//    ) {
//        logger.info("Updating zone: aimId={}, projectName={}, serviceName={}, environmentName={}, zoneName={}, data={}", aimId, projectName, serviceName, environmentName, zoneName, updatedZone);
//        return matrixService.updateZone(aimId, projectName, serviceName, environmentName, zoneName, updatedZone);
//    }

    @PutMapping("/aimId/{aimId}/project/{projectName}/service/{serviceName}/environment/{environmentName}/zone/{zoneName}")
    @Operation(
            summary = "Update Zone",
            description = "Update a zone by zone name within an environment, service, and project in an matrix identified by AIM ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Zone updated successfully"),
            @ApiResponse(responseCode = "404", description = "Zone not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<?> updateZone(
            @Parameter(name = "aimId", description = "AIM ID of the matrix") @PathVariable String aimId,
            @Parameter(name = "projectName", description = "Name of the project") @PathVariable String projectName,
            @Parameter(name = "serviceName", description = "Name of the service") @PathVariable String serviceName,
            @Parameter(name = "environmentName", description = "Name of the environment") @PathVariable String environmentName,
            @Parameter(name = "zoneName", description = "Name of the zone") @PathVariable String zoneName,
            @RequestBody EnvironmentMatrix.Zone updatedZone
    ) {
        logger.info("Updating zone: aimId={}, projectName={}, serviceName={}, environmentName={}, zoneName={}, data={}", aimId, projectName, serviceName, environmentName, zoneName, updatedZone);
        EnvironmentMatrix result = environmentMatrixService.updateZone(aimId, projectName, serviceName, environmentName, zoneName, updatedZone);
        if (result != null) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.status(404).body("Zone not found for the given parameters.");
        }
    }

    // Add custom key-value pairs at any level (Matrix, Project, Service, Environment, Zone) identified by AIM ID
    // Example URL patterns:
    // /api/matrixs/aimId/{aimId}/customFields/generic
    // /api/matrixs/aimId/{aimId}/customFields/generic?projectName=ProjectA
    // /api/matrixs/aimId/{aimId}/customFields/generic?projectName=ProjectA&serviceName=Service1
    // /api/matrixs/aimId/{aimId}/customFields/generic?projectName=ProjectA&serviceName=Service1&environmentName=Env1
    // /api/matrixs/aimId/{aimId}/customFields/generic?projectName=ProjectA&service
//    @PatchMapping("/aimId/{aimId}/customFields/generic")
    @Operation(
            summary = "Add Custom Key-Value Pairs",
            description = "Add custom key-value pairs at any level (Matrix, Project, Service, Environment, Zone) identified by AIM ID. Use query parameters to specify the level."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Custom fields added or updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "404", description = "Entity not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<?> addCustomKeyValueAtAnyLevel(
            @Parameter(name = "aimId", description = "AIM ID of the matrix") @PathVariable String aimId,
            @Parameter(name = "projectName", description = "Name of the project") @RequestParam(required = false) String projectName,
            @Parameter(name = "serviceName", description = "Name of the service") @RequestParam(required = false) String serviceName,
            @Parameter(name = "environmentName", description = "Name of the environment") @RequestParam(required = false) String environmentName,
            @Parameter(name = "zoneName", description = "Name of the zone") @RequestParam(required = false) String zoneName,
            @RequestBody(required = false) List<Map<String, String>> keyValuePairs
    ) {
        logger.info("Adding custom key-value pairs: aimId={}, projectName={}, serviceName={}, environmentName={}, zoneName={}, keyValuePairs={}", aimId, projectName, serviceName, environmentName, zoneName, keyValuePairs);
        try {
            if (keyValuePairs == null || keyValuePairs.isEmpty()) {
                return ResponseEntity.badRequest().body("Request body must contain key-value pairs.");
            }
            // Merge all key-value pairs, last value wins
            Map<String, String> mergedMap = new java.util.HashMap<>();
            for (Map<String, String> map : keyValuePairs) {
                mergedMap.putAll(map);
            }
            // Find existing keys at the target level before update
            EnvironmentMatrix matrix = environmentMatrixService.getMatrixByAimId(aimId);
            if (matrix == null) {
                return ResponseEntity.status(404).body("Matrix with aimId '" + aimId + "' not found.");
            }
            java.util.Set<String> existingKeys = new java.util.HashSet<>();
            if (projectName == null) {
                if (matrix.getCustomFields() != null) {
                    existingKeys.addAll(matrix.getCustomFields().keySet());
                }
            } else if (matrix.getProjects() != null) {
                for (EnvironmentMatrix.Project project : matrix.getProjects()) {
                    if (project.getProject().equals(projectName)) {
                        if (serviceName == null) {
//                            if (project.getCustomFields() != null) {
                            existingKeys.addAll(project.getCustomFields().keySet());
//                            }
                        } else if (project.getServices() != null) {
                            for (EnvironmentMatrix.Service service : project.getServices()) {
                                if (service.getServiceName().equals(serviceName)) {
                                    if (environmentName == null) {
                                        if (service.getCustomFields() != null) {
                                            existingKeys.addAll(service.getCustomFields().keySet());
                                        }
                                    } else if (service.getEnvironments() != null) {
                                        for (EnvironmentMatrix.Environment env : service.getEnvironments()) {
                                            if (env.getEnvironmentName().equals(environmentName)) {
                                                if (zoneName == null) {
                                                    if (env.getCustomFields() != null) {
                                                        existingKeys.addAll(env.getCustomFields().keySet());
                                                    }
                                                } else if (env.getZones() != null) {
                                                    for (EnvironmentMatrix.Zone zone : env.getZones()) {
                                                        if (zone.getZoneName().equals(zoneName)) {
                                                            if (zone.getCustomFields() != null) {
                                                                existingKeys.addAll(zone.getCustomFields().keySet());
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
            // Find which keys are being updated
            java.util.List<String> updatedKeys = new java.util.ArrayList<>();
            for (String key : mergedMap.keySet()) {
                if (existingKeys.contains(key)) {
                    updatedKeys.add(key);
                }
            }
            List<EnvironmentMatrix> result = environmentMatrixService.addCustomKeyValueAtAnyLevel(aimId, projectName, serviceName, environmentName, zoneName, mergedMap);
            if (result == null || result.isEmpty()) {
                // Determine which entity was not found
                EnvironmentMatrix invCheck = environmentMatrixService.getMatrixByAimId(aimId);
                if (invCheck == null) {
                    return ResponseEntity.status(404).body("Matrix with aimId '" + aimId + "' not found.");
                }
                if (projectName != null) {
                    boolean found = invCheck.getProjects() != null && invCheck.getProjects().stream().anyMatch(p -> p.getProject().equals(projectName));
                    if (!found)
                        return ResponseEntity.status(404).body("Project '" + projectName + "' not found in matrix.");
                }
                if (serviceName != null) {
                    boolean found = invCheck.getProjects() != null && invCheck.getProjects().stream()
                            .flatMap(p -> p.getServices() != null ? p.getServices().stream() : java.util.stream.Stream.empty())
                            .anyMatch(s -> s.getServiceName().equals(serviceName));
                    if (!found)
                        return ResponseEntity.status(404).body("Service '" + serviceName + "' not found in project.");
                }
                if (environmentName != null) {
                    boolean found = invCheck.getProjects() != null && invCheck.getProjects().stream()
                            .flatMap(p -> p.getServices() != null ? p.getServices().stream() : java.util.stream.Stream.empty())
                            .flatMap(s -> s.getEnvironments() != null ? s.getEnvironments().stream() : java.util.stream.Stream.empty())
                            .anyMatch(e -> e.getEnvironmentName().equals(environmentName));
                    if (!found)
                        return ResponseEntity.status(404).body("Environment '" + environmentName + "' not found in service.");
                }
                if (zoneName != null) {
                    boolean found = invCheck.getProjects() != null && invCheck.getProjects().stream()
                            .flatMap(p -> p.getServices() != null ? p.getServices().stream() : java.util.stream.Stream.empty())
                            .flatMap(s -> s.getEnvironments() != null ? s.getEnvironments().stream() : java.util.stream.Stream.empty())
                            .flatMap(e -> e.getZones() != null ? e.getZones().stream() : java.util.stream.Stream.empty())
                            .anyMatch(z -> z.getZoneName().equals(zoneName));
                    if (!found)
                        return ResponseEntity.status(404).body("Zone '" + zoneName + "' not found in environment.");
                }
                // Fallback
                return ResponseEntity.status(404).body("Entity not found for the given parameters.");
            }
            if (!updatedKeys.isEmpty()) {
                return ResponseEntity.ok("key already there, its updated with new value: " + String.join(", ", updatedKeys));
            }
            return ResponseEntity.ok(result);
        } catch (Exception ex) {
            logger.error("Error adding custom key-value pairs: {}", ex.getMessage(), ex);
            return ResponseEntity.status(500).body("Internal server error: " + ex.getMessage());
        }
    }

    @PutMapping("/aimId/{aimId}")
    @Operation(
            summary = "Update Matrix by AIM ID",
            description = "Update an EnvironmentMatrix matrix record by its AIM ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matrix updated successfully"),
            @ApiResponse(responseCode = "404", description = "Matrix not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<?> updateMatrixByAimId(
            @Parameter(name = "aimId", description = "AIM ID of the matrix") @PathVariable String aimId,
            @RequestBody EnvironmentMatrix updatedMatrix) {
        logger.info("Updating matrix with aimId: {}, data: {}", aimId, updatedMatrix);
        EnvironmentMatrix result = environmentMatrixService.updateMatrixByAimId(aimId, updatedMatrix);
        if (result != null) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.status(404).body("Matrix with aimId '" + aimId + "' not found.");
        }
    }



    @PutMapping("/aimIdUpdate/{aimId}")
    @Operation(
            summary = "Update Matrix by AIM ID",
            description = "Update an EnvironmentMatrix matrix record by its AIM ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matrix updated successfully"),
            @ApiResponse(responseCode = "404", description = "Matrix not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<?> updateMatrixByAimIdNew(
            @Parameter(name = "aimId", description = "AIM ID of the matrix") @PathVariable String aimId,
            @RequestBody EnvironmentMatrix updatedMatrix) {
        logger.info("Updating matrix with aimId: {}, data: {}", aimId, updatedMatrix);
        EnvironmentMatrix result = environmentMatrixService.updateMatrixByAimId(aimId, updatedMatrix);
        if (result != null) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.status(404).body("Matrix with aimId '" + aimId + "' not found.");
        }
    }


    //Add project to matrix
    @PostMapping("/{aimId}/projects")
    @Operation(
            summary = "Add project to matrix",
            description = "Add project to matrix"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Project added successfully"),
            @ApiResponse(responseCode = "404", description = "Matrix not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<EnvironmentMatrix> addProjectToMatrix(
            @Parameter(name = "aimId", description = "AIM ID of the matrix") @PathVariable String aimId,
            @RequestBody EnvironmentMatrix.Project newProject) {
        EnvironmentMatrix updatedMatrix = environmentMatrixService.addProjectToMatrix(aimId, newProject);
        return ResponseEntity.status(HttpStatus.CREATED).body(updatedMatrix);
    }


    @PostMapping("/{aimId}/projects/{projectName}/services")
    @Operation(
            summary = "Add Service to Project",
            description = "Add a new service to a project within an matrix identified by AIM ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Service added successfully"),
            @ApiResponse(responseCode = "404", description = "Project not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<EnvironmentMatrix> addServiceToProject(
            @Parameter(name = "aimId", description = "AIM ID of the matrix") @PathVariable String aimId,
            @Parameter(name = "projectName", description = "Name of the project") @PathVariable String projectName,
            @RequestBody EnvironmentMatrix.Service newService) {
        EnvironmentMatrix updatedMatrix = environmentMatrixService.addServiceToProject(aimId, projectName, newService);
        return ResponseEntity.status(HttpStatus.CREATED).body(updatedMatrix);
    }


    @PostMapping("/{aimId}/projects/{projectName}/services/{serviceName}/environments")
    @Operation(
            summary = "Add Environment to Service",
            description = "Add a new environment to a service within a project in an matrix identified by AIM ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Environment added successfully"),
            @ApiResponse(responseCode = "404", description = "Service not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<EnvironmentMatrix> addEnvironmentToService(
            @Parameter(name = "aimId", description = "AIM ID of the matrix") @PathVariable String aimId,
            @Parameter(name = "projectName", description = "Name of the project") @PathVariable String projectName,
            @Parameter(name = "serviceName", description = "Name of the service") @PathVariable String serviceName,
            @RequestBody EnvironmentMatrix.Environment newEnvironment) {
        EnvironmentMatrix updatedMatrix = environmentMatrixService.addEnvironmentToService(aimId, projectName, serviceName, newEnvironment);
        return ResponseEntity.status(HttpStatus.CREATED).body(updatedMatrix);
    }

    @PostMapping("/{aimId}/projects/{projectName}/services/{serviceName}/environments/{environmentName}/zones")
    @Operation(
            summary = "Add Zone to Environment",
            description = "Add a new zone to an environment within a service and project in an matrix identified by AIM ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Zone added successfully"),
            @ApiResponse(responseCode = "404", description = "Environment not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<EnvironmentMatrix> addZoneToEnvironment(
            @Parameter(name = "aimId", description = "AIM ID of the matrix") @PathVariable String aimId,
            @Parameter(name = "projectName", description = "Name of the project") @PathVariable String projectName,
            @Parameter(name = "serviceName", description = "Name of the service") @PathVariable String serviceName,
            @Parameter(name = "environmentName", description = "Name of the environment") @PathVariable String environmentName,
            @RequestBody EnvironmentMatrix.Zone newZone) {
        EnvironmentMatrix updatedMatrix = environmentMatrixService.addZoneToEnvironment(aimId, projectName, serviceName, environmentName, newZone);
        return ResponseEntity.ok(updatedMatrix);
    }



    @DeleteMapping("/{aimId}/projects/{projectName}")
    @Operation(
            summary = "Delete Project from Matrix",
            description = "Delete a project from the matrix identified by AIM ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Project deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Project not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<EnvironmentMatrix> deleteProjectFromMatrix(
            @Parameter(name = "aimId", description = "AIM ID of the matrix") @PathVariable String aimId,
            @Parameter(name = "projectName", description = "Name of the project") @PathVariable String projectName) {
        EnvironmentMatrix updatedMatrix = environmentMatrixService.deleteProjectFromMatrix(aimId, projectName);
        return ResponseEntity.ok(updatedMatrix);
    }

    @DeleteMapping("/{aimId}/projects/{projectName}/services/{serviceName}")
    @Operation(
            summary = "Delete Service from Project",
            description = "Delete a service from a project within an matrix identified by AIM ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Service deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Service not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<EnvironmentMatrix> deleteServiceFromProject(
            @Parameter(name = "aimId", description = "AIM ID of the matrix") @PathVariable String aimId,
            @Parameter(name = "projectName", description = "Name of the project") @PathVariable String projectName,
            @Parameter(name = "serviceName", description = "Name of the service") @PathVariable String serviceName) {
        EnvironmentMatrix updatedMatrix = environmentMatrixService.deleteServiceFromProject(aimId, projectName, serviceName);
        return ResponseEntity.ok(updatedMatrix);
    }


    // DELETE /api/environmentmatrix/{aimId}/projects/{projectName}/services/{serviceName}/environments/{environmentName}
    @DeleteMapping("/{aimId}/projects/{projectName}/services/{serviceName}/environments/{environmentName}")
    @Operation(
            summary = "Delete Environment from Service",
            description = "Delete an environment from a service within a project in an matrix identified by AIM ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Environment deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Environment not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<EnvironmentMatrix> deleteEnvironmentFromService(
            @Parameter(name = "aimId", description = "AIM ID of the matrix") @PathVariable String aimId,
            @Parameter(name = "projectName", description = "Name of the project") @PathVariable String projectName,
            @Parameter(name = "serviceName", description = "Name of the service") @PathVariable String serviceName,
            @Parameter(name = "environmentName", description = "Name of the environment") @PathVariable String environmentName) {
        EnvironmentMatrix updatedMatrix = environmentMatrixService.deleteEnvironmentFromService(aimId, projectName, serviceName, environmentName);
        return ResponseEntity.ok(updatedMatrix);
    }

    // DELETE /api/environmentmatrix/{aimId}/projects/{projectName}/services/{serviceName}/environments/{environmentName}/zones/{zoneName}
    @DeleteMapping("/{aimId}/projects/{projectName}/services/{serviceName}/environments/{environmentName}/zones/{zoneName}")
    @Operation(
            summary = "Delete Zone from Environment",
            description = "Delete a zone from an environment within a service and project in an matrix identified by AIM ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Zone deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Zone not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<EnvironmentMatrix> deleteZoneFromEnvironment(
            @Parameter(name = "aimId", description = "AIM ID of the matrix") @PathVariable String aimId,
            @Parameter(name = "projectName", description = "Name of the project") @PathVariable String projectName,
            @Parameter(name = "serviceName", description = "Name of the service") @PathVariable String serviceName,
            @Parameter(name = "environmentName", description = "Name of the environment") @PathVariable String environmentName,
            @Parameter(name = "zoneName", description = "Name of the zone") @PathVariable String zoneName) {
        EnvironmentMatrix updatedMatrix = environmentMatrixService.deleteZoneFromEnvironment(
                aimId, projectName, serviceName, environmentName, zoneName);
        return ResponseEntity.ok(updatedMatrix);
    }


    @PatchMapping("/aimId/{aimId}/customFields/generic")
    @Operation(
            summary = "Add custom field at any stage",
            description = "Add a custom field at matrix, Project, Service, Environment, or Zone level. Use query parameters to specify the level."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Custom field(s) added successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "404", description = "Entity not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<?> addCustomFieldAtAnyStage(
            @Parameter(name = "aimId", description = "AIM ID of the matrix") @PathVariable String aimId,
            @Parameter(name = "projectName", description = "Name of the project") @RequestParam(required = false) String projectName,
            @Parameter(name = "serviceName", description = "Name of the service") @RequestParam(required = false) String serviceName,
            @Parameter(name = "environmentName", description = "Name of the environment") @RequestParam(required = false) String environmentName,
            @Parameter(name = "zoneName", description = "Name of the zone") @RequestParam(required = false) String zoneName,
            @RequestBody List<Map<String, String>> customFields
    ) {
        try {
            boolean success = environmentMatrixService.addCustomFieldAtAnyStage(
                    aimId, projectName, serviceName, environmentName, zoneName, customFields);
            if (success) {
                return ResponseEntity.ok("Custom field(s) added successfully.");
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Target entity not found for the given parameters.");
            }
        } catch (ResourceNotFoundException | ValidationException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Internal server error while adding custom field.");
        }
    }

    @PostMapping("/aimId/{aimId}/customFields/delete")
    @Operation(
            summary = "Delete custom fields at any stage",
            description = "Delete custom fields at matrix, project, service, environment, or zone level. Use query parameters to specify the level."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Custom fields deleted successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "404", description = "Entity not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<?> deleteCustomFieldsAtAnyStage(
            @Parameter(name = "aimId", description = "AIM ID of the matrix") @PathVariable String aimId,
            @Parameter(name = "projectName", description = "Name of the project") @RequestParam(required = false) String projectName,
            @Parameter(name = "serviceName", description = "Name of the service") @RequestParam(required = false) String serviceName,
            @Parameter(name = "environmentName", description = "Name of the environment") @RequestParam(required = false) String environmentName,
            @Parameter(name = "zoneName", description = "Name of the zone") @RequestParam(required = false) String zoneName,
            @RequestBody List<String> keysToDelete
    ) {
        try {
            EnvironmentMatrix updatedMatrix = environmentMatrixService.deleteCustomFieldsAtAnyStage(
                    aimId, projectName, serviceName, environmentName, zoneName, keysToDelete
            );
            return ResponseEntity.ok(updatedMatrix);
        } catch (ResourceNotFoundException | ValidationException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Internal server error while deleting custom fields.");
        }
    }



}
