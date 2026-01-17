package org.example.gym_app.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.gym_app.model.AuditLog;
import org.example.gym_app.repository.AuditLogRepository;

import java.time.LocalDateTime;

/**
 * Service d'audit pour tracer les actions sensibles
 */
@ApplicationScoped
public class AuditService {

    @Inject
    AuditLogRepository auditLogRepository;

    /**
     * Log une action avec succès
     */
    public void logAction(String username, String action, String entityType, Long entityId, String details, String ipAddress) {
        log(username, action, entityType, entityId, details, ipAddress, true);
    }

    /**
     * Log une action échouée
     */
    public void logFailedAction(String username, String action, String entityType, String details, String ipAddress) {
        log(username, action, entityType, null, details, ipAddress, false);
    }

    /**
     * Log générique
     */
    private void log(String username, String action, String entityType, Long entityId, String details, String ipAddress, boolean success) {
        try {
            AuditLog log = new AuditLog();
            log.setUsername(username != null ? username : "anonymous");
            log.setAction(action);
            log.setEntityType(entityType);
            log.setEntityId(entityId);
            log.setDetails(details != null ? truncate(details, 1000) : null);
            log.setIpAddress(ipAddress);
            log.setTimestamp(LocalDateTime.now());
            log.setSuccess(success);

            auditLogRepository.save(log);

            // Log console pour debug
            System.out.println(String.format("[AUDIT] %s | %s | %s | %s | %s",
                username, action, entityType, success ? "SUCCESS" : "FAILED", details));
        } catch (Exception e) {
            // Ne pas bloquer l'app si audit échoue
            System.err.println("[AUDIT ERROR] Failed to log action: " + e.getMessage());
        }
    }

    /**
     * Helpers pour actions communes
     */
    public void logLogin(String username, String ipAddress, boolean success) {
        if (success) {
            logAction(username, "LOGIN", "USER", null, "User logged in", ipAddress);
        } else {
            logFailedAction(username, "LOGIN", "USER", "Failed login attempt", ipAddress);
        }
    }

    public void logLogout(String username, String ipAddress) {
        logAction(username, "LOGOUT", "USER", null, "User logged out", ipAddress);
    }

    public void logCreate(String username, String entityType, Long entityId, String details, String ipAddress) {
        logAction(username, "CREATE", entityType, entityId, details, ipAddress);
    }

    public void logUpdate(String username, String entityType, Long entityId, String details, String ipAddress) {
        logAction(username, "UPDATE", entityType, entityId, details, ipAddress);
    }

    public void logDelete(String username, String entityType, Long entityId, String details, String ipAddress) {
        logAction(username, "DELETE", entityType, entityId, details, ipAddress);
    }

    private String truncate(String str, int maxLength) {
        return str.length() > maxLength ? str.substring(0, maxLength) : str;
    }
}

