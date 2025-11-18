package com.amex.identityops.environmentmatrix.hydra.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;

@Document(collection = "EnvironmentMatrix")
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
public class EnvironmentMatrix {
    @JsonIgnore
    @Id
    private String id;
    @NotBlank(message = "AIM ID is required")
    private String aimId;
    private String applicationName;
    private Map<String, String> customFields;
    @NotNull(message = "Projects list cannot be null")
    @Size(min = 1, message = "At least one project is required")
    private List<Project> projects;

    public EnvironmentMatrix() {
        // Do not initialize customFields here
    }

    public EnvironmentMatrix(String id, String aimId, String applicationName, Map<String, String> customFieldsMap, List<Project> projects) {
        this.id = id;
        this.aimId = aimId;
        this.applicationName = applicationName;
        this.customFields = customFieldsMap;
        this.projects = projects;
    }

    public Map<String, String> getCustomFields() {
        return (customFields == null || customFields.isEmpty()) ? null : customFields;
    }


    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Getter
    @Setter
    public static class Project {
        @NotBlank(message = "Project name is required")
        private String project;
        @NotNull(message = "Services list cannot be null")
        @Size(min = 1, message = "At least one service is required")
        private List<Service> services;
        private Map<String, String> customFields;

        public Project() {
        }

        public Project(String project, List<Service> services, Map<String, String> customFields) {
            this.project = project;
            this.services = services;
            this.customFields = customFields != null ? customFields : new java.util.HashMap<>();
        }

        public Map<String, String> getCustomFields() {
            return (customFields == null || customFields.isEmpty()) ? null : customFields;
        }

        public void setCustomFields(Map<String, String> customFields) {
            this.customFields = customFields != null ? customFields : new java.util.HashMap<>();
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Getter
    @Setter
    public static class Service {
        @NotBlank(message = "Service name is required")
        private String serviceName;
        private ServiceStatus serviceStatus;
        private ApplicationDomain applicationDomain;
        private HostingPlatform hostingPlatform;



        @NotNull(message = "Environments list cannot be null")
        @Size(min = 1, message = "At least one environment is required")
        private List<Environment> environments;
        private Map<String, String> customFields;


        public Service() {
        }

        public Service(String serviceName,ServiceStatus serviceStatus, ApplicationDomain applicationDomain, HostingPlatform hostingPlatform, List<Environment> environments, Map<String, String> customFields) {
            this.serviceName = serviceName;
            this.serviceStatus = serviceStatus;
            this.applicationDomain = applicationDomain;
            this.hostingPlatform = hostingPlatform;
            this.environments = environments;
            this.customFields = customFields != null ? customFields : new java.util.HashMap<>();

        }

        public Map<String, String> getCustomFields() {
            return (customFields == null || customFields.isEmpty()) ? null : customFields;
        }

        public void setCustomFields(Map<String, String> customFields) {
            this.customFields = customFields != null ? customFields : new java.util.HashMap<>();
        }


        public enum HostingPlatform {
            HYDRA,
            AWS,
            GCP
        }
        public enum ServiceStatus {
            DECOMMISSION,
            NON_LIVE,
            LIVE
        }

        public enum ApplicationDomain {
            INTERNET,
            INTRANET
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Getter
    @Setter
    public static class Environment {
        @NotBlank(message = "Environment name is required")
        private EnvironmentName environmentName;
        private String hydraGtm;
        private String canonicalNameHydra;
        private String ecpGtm;
        private String firewallProfile;
        @NotNull(message = "Zones list cannot be null")
        @Size(min = 1, message = "At least one zone is required")
        private List<Zone> zones;
        private Map<String, String> customFields;

        public Environment() {
        }

        public Environment(EnvironmentName environmentName, String hydraGtm, String canonicalNameHydra, String ecpGtm, String firewallProfile, List<Zone> zones, Map<String, String> customFields) {
            this.environmentName = environmentName;
            this.hydraGtm = hydraGtm;
            this.canonicalNameHydra = canonicalNameHydra;
            this.ecpGtm = ecpGtm;
            this.firewallProfile = firewallProfile;
            this.zones = zones;
            this.customFields = customFields != null ? customFields : new java.util.HashMap<>();
        }

        public Map<String, String> getCustomFields() {
            return (customFields == null || customFields.isEmpty()) ? null : customFields;
        }

        public void setCustomFields(Map<String, String> customFields) {
            this.customFields = customFields != null ? customFields : new java.util.HashMap<>();
        }


        public enum EnvironmentName {
            E1,
            E2,
            E3IPC1,
            E3IPC2
        }
    }
    @Getter
    @Setter
    public static class CpuMemory {
        private String value;
        private String unit;
        public CpuMemory() {}
        public CpuMemory(String value, String unit) {
            this.value = value;
            this.unit = unit;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Getter
    @Setter
    public static class Zone {
        @NotBlank(message = "Zone name is required")
        private String zoneName;
        private String vipName;
        private String vipIp;
        private List<String> f5Device;
        private String firewall;
        private int podCount;
        private CpuMemory cpu;
        private CpuMemory memory;
        private Map<String, String> customFields;

        public Zone() {
        }

        public Zone(String zoneName, String vipName, String vipIp, List<String> f5Device, String firewall, int podCount, CpuMemory cpu, CpuMemory memory, Map<String, String> customFields) {
            this.zoneName = zoneName;
            this.vipName = vipName;
            this.vipIp = vipIp;
            this.f5Device = f5Device;
            this.firewall = firewall;
            this.podCount = podCount;
            this.cpu = cpu;
            this.memory = memory;
            this.customFields = customFields != null ? customFields : new java.util.HashMap<>();
        }
              public Map<String, String> getCustomFields() {
            return (customFields == null || customFields.isEmpty()) ? null : customFields;
        }

        public void setCustomFields(Map<String, String> customFields) {
            this.customFields = customFields != null ? customFields : new java.util.HashMap<>();
        }
    }
}
