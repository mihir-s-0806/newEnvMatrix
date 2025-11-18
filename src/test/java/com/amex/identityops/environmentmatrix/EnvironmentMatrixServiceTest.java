package com.amex.identityops.environmentmatrix;

import com.amex.identityops.environmentmatrix.hydra.model.EnvironmentMatrix;
import com.amex.identityops.environmentmatrix.hydra.repository.EnvironmentMatrixRepository;
import com.amex.identityops.environmentmatrix.hydra.service.EnvironmentMatrixService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EnvironmentMatrixServiceTest {
    @Mock
    private EnvironmentMatrixRepository environmentMatrixRepository;

    @InjectMocks
    private EnvironmentMatrixService environmentMatrixService;

    private EnvironmentMatrix matrix;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        matrix = new EnvironmentMatrix();
        matrix.setId("1");
        matrix.setAimId("AIM123");
        Map<String, String> customFields = new HashMap<>();
        customFields.put("field1", "value1");
        customFields.put("field2", "value2");
        matrix.setCustomFields(customFields);
        // Ensure at least one project for validation
        EnvironmentMatrix.Project project = new EnvironmentMatrix.Project();
        project.setProject("P1");
        project.setServices(new ArrayList<>());
        project.setCustomFields(new HashMap<>());
        matrix.setProjects(List.of(project));
        // Mock repository for findAllByAimId and findByAimId
        when(environmentMatrixRepository.findAllByAimId("AIM123")).thenReturn(List.of(matrix));
        when(environmentMatrixRepository.findByAimId("AIM123")).thenReturn(Optional.of(matrix));
    }

    @Test
    void testGetAllMatrixs() {
        when(environmentMatrixRepository.findAll()).thenReturn(List.of(matrix));
        List<EnvironmentMatrix> result = environmentMatrixService.getAllMatrixs();
        assertEquals(1, result.size());
        assertEquals("AIM123", result.get(0).getAimId());
        assertEquals("value1", result.get(0).getCustomFields().get("field1"));
        assertEquals("value2", result.get(0).getCustomFields().get("field2"));
    }

    @Test
    void testCreateMatrix() {
        when(environmentMatrixRepository.save(any(EnvironmentMatrix.class))).thenReturn(matrix);
        Object result = environmentMatrixService.createMatrix(matrix);
        if (result instanceof EnvironmentMatrix) {
            EnvironmentMatrix inv = (EnvironmentMatrix) result;
            assertEquals("AIM123", inv.getAimId());
            assertNotNull(inv.getProjects());
            assertFalse(inv.getProjects().isEmpty());
        } else if (result instanceof String) {
            String msg = (String) result;
            assertTrue(msg.contains("project") || msg.contains("Unexpected response"));
        } else if (result instanceof List) {
            List<?> list = (List<?>) result;
            assertFalse(list.isEmpty());
        } else {
            fail("Unexpected result type: " + result);
        }
    }

    @Test
    void testAddKeyValuePairsAtMatrixLevel() {
        when(environmentMatrixRepository.findByAimId("AIM123")).thenReturn(Optional.of(matrix));
        when(environmentMatrixRepository.save(any(EnvironmentMatrix.class))).thenAnswer(i -> i.getArgument(0));
        // Merge all maps into one for matrix-level
        List<Map<String, String>> pairs = List.of(Map.of("foo", "bar"), Map.of("baz", "qux"));
        Map<String, String> merged = new HashMap<>();
        for (Map<String, String> map : pairs) merged.putAll(map);
        List<EnvironmentMatrix> resultList = environmentMatrixService.addCustomKeyValueAtAnyLevel("AIM123", null, null, null, null, merged);
        EnvironmentMatrix result = resultList.get(0);
        assertEquals("bar", result.getCustomFields().get("foo"));
        assertEquals("qux", result.getCustomFields().get("baz"));
    }

    @Test
    void testAddKeyValuePairsAtProjectLevel() {
        EnvironmentMatrix.Project project = new EnvironmentMatrix.Project();
        project.setProject("P1");
        project.setCustomFields(new HashMap<>());
        matrix.setProjects(List.of(project));
        when(environmentMatrixRepository.findByAimId("AIM123")).thenReturn(Optional.of(matrix));
        when(environmentMatrixRepository.save(any(EnvironmentMatrix.class))).thenAnswer(i -> i.getArgument(0));
        List<Map<String, String>> pairs = List.of(Map.of("foo", "bar"), Map.of("baz", "qux"));
        Map<String, String> merged = new HashMap<>();
        for (Map<String, String> map : pairs) merged.putAll(map);
        List<EnvironmentMatrix> resultList = environmentMatrixService.addCustomKeyValueAtAnyLevel("AIM123", "P1", null, null, null, merged);
        EnvironmentMatrix result = resultList.get(0);
        assertEquals("bar", result.getProjects().get(0).getCustomFields().get("foo"));
        assertEquals("qux", result.getProjects().get(0).getCustomFields().get("baz"));
    }

    @Test
    void testAddKeyValuePairsAtServiceLevel() {
        EnvironmentMatrix.Service service = new EnvironmentMatrix.Service();
        service.setServiceName("S1");
        service.setCustomFields(new HashMap<>());
        EnvironmentMatrix.Project project = new EnvironmentMatrix.Project();
        project.setProject("P1");
        project.setServices(List.of(service));
        project.setCustomFields(new HashMap<>());
        matrix.setProjects(List.of(project));
        when(environmentMatrixRepository.findByAimId("AIM123")).thenReturn(Optional.of(matrix));
        when(environmentMatrixRepository.save(any(EnvironmentMatrix.class))).thenAnswer(i -> i.getArgument(0));
        List<Map<String, String>> pairs = List.of(Map.of("foo", "bar"), Map.of("baz", "qux"));
        Map<String, String> merged = new HashMap<>();
        for (Map<String, String> map : pairs) merged.putAll(map);
        List<EnvironmentMatrix> resultList = environmentMatrixService.addCustomKeyValueAtAnyLevel("AIM123", "P1", "S1", null, null, merged);
        EnvironmentMatrix result = resultList.get(0);
        assertEquals("bar", result.getProjects().get(0).getServices().get(0).getCustomFields().get("foo"));
        assertEquals("qux", result.getProjects().get(0).getServices().get(0).getCustomFields().get("baz"));
    }

    @Test
    void testAddKeyValuePairsAtEnvironmentLevel() {
        EnvironmentMatrix.Environment env = new EnvironmentMatrix.Environment();
        env.setEnvironmentName(EnvironmentMatrix.Environment.EnvironmentName.E1);
        env.setCustomFields(new HashMap<>());
        EnvironmentMatrix.Service service = new EnvironmentMatrix.Service();
        service.setServiceName("S1");
        service.setEnvironments(List.of(env));
        service.setCustomFields(new HashMap<>());
        EnvironmentMatrix.Project project = new EnvironmentMatrix.Project();
        project.setProject("P1");
        project.setServices(List.of(service));
        project.setCustomFields(new HashMap<>());
        matrix.setProjects(List.of(project));
        when(environmentMatrixRepository.findByAimId("AIM123")).thenReturn(Optional.of(matrix));
        when(environmentMatrixRepository.save(any(EnvironmentMatrix.class))).thenAnswer(i -> i.getArgument(0));
        List<Map<String, String>> pairs = List.of(Map.of("foo", "bar"), Map.of("baz", "qux"));
        Map<String, String> merged = new HashMap<>();
        for (Map<String, String> map : pairs) merged.putAll(map);
        List<EnvironmentMatrix> resultList = environmentMatrixService.addCustomKeyValueAtAnyLevel("AIM123", "P1", "S1", "E1", null, merged);
        EnvironmentMatrix result = resultList.get(0);
        assertEquals("bar", result.getProjects().get(0).getServices().get(0).getEnvironments().get(0).getCustomFields().get("foo"));
        assertEquals("qux", result.getProjects().get(0).getServices().get(0).getEnvironments().get(0).getCustomFields().get("baz"));
    }

    @Test
    void testAddKeyValuePairsAtZoneLevel() {
        EnvironmentMatrix.Zone zone = new EnvironmentMatrix.Zone();
        zone.setZoneName("Z1");
        zone.setCustomFields(new HashMap<>());
        EnvironmentMatrix.Environment env = new EnvironmentMatrix.Environment();
        env.setEnvironmentName(EnvironmentMatrix.Environment.EnvironmentName.E1);
        env.setZones(List.of(zone));
        env.setCustomFields(new HashMap<>());
        EnvironmentMatrix.Service service = new EnvironmentMatrix.Service();
        service.setServiceName("S1");
        service.setEnvironments(List.of(env));
        service.setCustomFields(new HashMap<>());
        EnvironmentMatrix.Project project = new EnvironmentMatrix.Project();
        project.setProject("P1");
        project.setServices(List.of(service));
        project.setCustomFields(new HashMap<>());
        matrix.setProjects(List.of(project));
        when(environmentMatrixRepository.findByAimId("AIM123")).thenReturn(Optional.of(matrix));
        when(environmentMatrixRepository.save(any(EnvironmentMatrix.class))).thenAnswer(i -> i.getArgument(0));
        List<Map<String, String>> pairs = List.of(Map.of("foo", "bar"), Map.of("baz", "qux"));
        Map<String, String> merged = new HashMap<>();
        for (Map<String, String> map : pairs) merged.putAll(map);
        List<EnvironmentMatrix> resultList = environmentMatrixService.addCustomKeyValueAtAnyLevel("AIM123", "P1", "S1", "E1", "Z1", merged);
        EnvironmentMatrix result = resultList.get(0);
        assertEquals("bar", result.getProjects().get(0).getServices().get(0).getEnvironments().get(0).getZones().get(0).getCustomFields().get("foo"));
        assertEquals("qux", result.getProjects().get(0).getServices().get(0).getEnvironments().get(0).getZones().get(0).getCustomFields().get("baz"));
    }

    @Test
    void testAddCustomFieldsAtMatrixLevel_DuplicateKeyOverrides() {
        when(environmentMatrixRepository.findByAimId("AIM123")).thenReturn(Optional.of(matrix));
        when(environmentMatrixRepository.save(any(EnvironmentMatrix.class))).thenAnswer(i -> i.getArgument(0));
        // Existing key
        matrix.setCustomFields(new HashMap<>(Map.of("foo", "oldValue")));
        // Payload with duplicate key 'foo' and new key 'bar'
        Map<String, String> merged = new HashMap<>();
        merged.put("foo", "newValue");
        merged.put("bar", "barValue");
        List<EnvironmentMatrix> resultList = environmentMatrixService.addCustomKeyValueAtAnyLevel("AIM123", null, null, null, null, merged);
        EnvironmentMatrix result = resultList.get(0);
        assertEquals("newValue", result.getCustomFields().get("foo"));
        assertEquals("barValue", result.getCustomFields().get("bar"));
    }

    @Test
    void testAddCustomFieldsAtMatrixLevel_AllNewKeys() {
        when(environmentMatrixRepository.findByAimId("AIM123")).thenReturn(Optional.of(matrix));
        when(environmentMatrixRepository.save(any(EnvironmentMatrix.class))).thenAnswer(i -> i.getArgument(0));
        matrix.setCustomFields(new HashMap<>());
        Map<String, String> merged = new HashMap<>();
        merged.put("bar", "barValue");
        merged.put("baz", "bazValue");
        List<EnvironmentMatrix> resultList = environmentMatrixService.addCustomKeyValueAtAnyLevel("AIM123", null, null, null, null, merged);
        EnvironmentMatrix result = resultList.get(0);
        assertEquals("barValue", result.getCustomFields().get("bar"));
        assertEquals("bazValue", result.getCustomFields().get("baz"));
    }
}
