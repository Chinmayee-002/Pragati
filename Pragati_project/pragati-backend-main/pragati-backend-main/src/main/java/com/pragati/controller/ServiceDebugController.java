package com.pragati.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/debug")
@CrossOrigin(origins = "*")
public class ServiceDebugController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Diagnostic endpoint to check presence of a service id in both
     * `service_offerings` and legacy `services` tables.
     * GET /api/debug/services/{id}
     */
    @GetMapping("/services/{id}")
    public ResponseEntity<Map<String, Object>> getServiceDiagnostics(@PathVariable Long id) {
        Map<String, Object> resp = new HashMap<>();
        resp.put("id", id);

        // Check service_offerings
        try {
            Map<String, Object> row = jdbcTemplate.queryForMap("SELECT * FROM service_offerings WHERE id = ?", id);
            resp.put("service_offerings", row);
            resp.put("found_in_service_offerings", true);
        } catch (DataAccessException ex) {
            resp.put("service_offerings", null);
            resp.put("found_in_service_offerings", false);
            resp.put("service_offerings_error", ex.getMessage());
        }

        // Check legacy services table
        try {
            Map<String, Object> row = jdbcTemplate.queryForMap("SELECT * FROM services WHERE id = ?", id);
            resp.put("services", row);
            resp.put("found_in_services", true);
        } catch (DataAccessException ex) {
            resp.put("services", null);
            resp.put("found_in_services", false);
            resp.put("services_error", ex.getMessage());
        }

        boolean anyFound = Boolean.TRUE.equals(resp.get("found_in_service_offerings")) || Boolean.TRUE.equals(resp.get("found_in_services"));
        resp.put("any_found", anyFound);

        if (!anyFound) {
            resp.put("message", "Service not found in either table. Check DB schema or table names.");
            return ResponseEntity.status(404).body(resp);
        }

        resp.put("message", "Service found (see tables above).");
        return ResponseEntity.ok(resp);
    }
}
