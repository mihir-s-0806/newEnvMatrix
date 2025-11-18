package com.amex.identityops.prr.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;
import java.util.Map;

@Document(collection = "PRR")
@Getter
@Setter
public class PRR {
    @Id
    private String id;

    @Indexed(unique = true) // Ensure aimId is unique in MongoDB
    private String aimId;

    private BasicInformation basicInformation;
    private FeatureAndDesignDetails featureAndDesignDetails;
    private PlatformConfiguration platformConfiguration;
    private DeploymentAndGTMConfiguration deploymentAndGTMConfiguration;
    private ObservabilityAndMonitoring observabilityAndMonitoring;
    private List<TestingReadiness> testingReadiness;
    private List<OnboardingAndIntegrations> onboardingAndIntegrations;
    private Documentation documentation;
    private ApprovalsAndSignOff approvalsAndSignOff;

    // New field: Approval Status
    private ApprovalStatus approvalStatus;

    // New field: Custom Fields (Map of key-value pairs)
    private Map<String, String> customFields;

    @Getter
    @Setter
    public static class BasicInformation {
        private Platform platform;
        private String projectName;
        private String functionName;
        private Status status;
        private String releaseDate;
    }

    @Getter
    @Setter
    public static class FeatureAndDesignDetails {
        private String featureDetails;
        private String apiDesign;
        private List<String> apiEndpoints;
        private String flowDiagram;
        private ToggleFeatures toggleFeatures;
        private String gitHubRepo;

        @Getter
        @Setter
        public static class ToggleFeatures {
            private String value;
        }
    }

    @Getter
    @Setter
    public static class PlatformConfiguration {
        private GlooHsm glooHsm;
        private NumberOfZones numberOfZones;
        private List<String> consumers;

        @Getter
        @Setter
        public static class GlooHsm {
            private GlooHsmType type;
            private Color color;
        }

        @Getter
        @Setter
        public static class NumberOfZones {
            private int value;
            private Color color;
        }
    }

    @Getter
    @Setter
    public static class DeploymentAndGTMConfiguration {
        private GtmStatus gtmStatus;
        private String healthCheckURL;
    }

    @Getter
    @Setter
    public static class ObservabilityAndMonitoring {
        private List<DashboardLink> dashboardLinks;
        private AlertsConfigured alertsConfigured;

        @Getter
        @Setter
        public static class DashboardLink {
            private String environment;
            private List<Platform> platforms;

            @Getter
            @Setter
            public static class Platform {
                private String name;
                private String url;
            }
        }

        @Getter
        @Setter
        public static class AlertsConfigured {
            private AlertsConfiguredStatus status;
            private String details;
        }
    }

    @Getter
    @Setter
    public static class TestingReadiness {
        private String testName;
        private TestStatusEnum status;
        private String comments;
    }

    @Getter
    @Setter
    public static class OnboardingAndIntegrations {
        private String onboardingAppName;
        private AlertsConfiguredStatus status;
        private Color color;
        private String comments;
    }

    @Getter
    @Setter
    public static class Documentation {
        private String additionalSreDocumentation;
    }

    @Getter
    @Setter
    public static class ApprovalsAndSignOff {
        private Approval sreReviewer;
        private Approval qaLead;
        private Approval productOwnerTpm;
        private Approval engineeringOwner;

        @Getter
        @Setter
        public static class Approval {
            private String name;
            private String date;
            private String comments;
        }
    }

    // New class: Approval Status
    @Getter
    @Setter
    public static class ApprovalStatus {
        private StatusEnum status; // Enum: APPROVED, SUBMITTED, REJECTED
        private UpdatedBy updatedBy; // Nested object with name and emailId

        @Getter
        @Setter
        public static class UpdatedBy {
            private String name;
            private String emailId;
        }

        public enum StatusEnum {
            APPROVED,
            SUBMITTED,
            REJECTED
        }
    }

    public enum Platform {
        HYDRA, ONE_DATA, TIMS, AWS, GCP
    }

    public enum Status {
        LIVE, NONLIVE
    }

    public enum GlooHsmType {
        GLOO, HSM
    }

    public enum Color {
        GREEN, RED
    }

    public enum GtmStatus {
        TOPOLOGY, ROUND_ROBIN, RATIO, NOT_APPLICABLE
    }

    public enum AlertsConfiguredStatus {
        YES, NO
    }

    public enum TestStatusEnum {
        PASS, FAIL;
    }
}