import java.util.*;

/**
 * Data Structure Used: LinkedHashMap<String, SecurityAlert>
 *
 * Significance:
 *  - O(1) average lookup by alertId (HashMap behaviour)
 *  - Maintains insertion order (LinkedList behaviour) so alerts are
 *    displayed chronologically in the UI table without extra sorting.
 *  - Prevents duplicate alert IDs automatically.
 *  - CriticalAlerts list is a separate ArrayList for O(1) add and fast
 *    iteration when only CRITICAL/HIGH severity is needed.
 */
public class AlertManager {

    // Primary store – preserves insertion order, O(1) access by ID
    private final LinkedHashMap<String, SecurityAlert> alertMap = new LinkedHashMap<>();

    // Secondary fast-access list for CRITICAL & HIGH alerts
    private final List<SecurityAlert> criticalAlerts = new ArrayList<>();

    private int idCounter = 1;

    // ── Add ──────────────────────────────────────────────────────────────
    public SecurityAlert addAlert(String rawMessage) {
        String id    = "ALT-" + String.format("%04d", idCounter++);
        SecurityAlert alert = new SecurityAlert(id, rawMessage);
        alertMap.put(id, alert);
        if (alert.getSeverity().equals("CRITICAL") || alert.getSeverity().equals("HIGH")) {
            criticalAlerts.add(alert);
        }
        return alert;
    }

    // ── Remove ───────────────────────────────────────────────────────────
    public boolean removeAlert(String alertId) {
        SecurityAlert removed = alertMap.remove(alertId);
        if (removed != null) {
            criticalAlerts.remove(removed);
            return true;
        }
        return false;
    }

    // ── Queries ──────────────────────────────────────────────────────────
    public Collection<SecurityAlert> getAllAlerts()      { return alertMap.values(); }
    public List<SecurityAlert>       getCriticalAlerts() { return Collections.unmodifiableList(criticalAlerts); }
    public SecurityAlert             getAlert(String id) { return alertMap.get(id); }
    public int                       getTotalCount()     { return alertMap.size(); }
    public int                       getCriticalCount()  { return criticalAlerts.size(); }

    public int getCountBySeverity(String sev) {
        int c = 0;
        for (SecurityAlert a : alertMap.values())
            if (a.getSeverity().equals(sev)) c++;
        return c;
    }

    // ── Pre-loaded sample alerts ─────────────────────────────────────────
    public void loadSampleAlerts() {
        addAlert("ALERT: Suspicious login attempt detected on server-01");
        addAlert("ALERT: Critical data breach detected in production DB");
        addAlert("ALERT: Intrusion detected from IP 192.168.1.45");
        addAlert("ALERT: Malware signature found in uploaded file report.exe");
        addAlert("ALERT: DDoS attack in progress on port 443");
        addAlert("ALERT: Phishing email intercepted for user jdoe@corp.com");
        addAlert("ALERT: Ransomware file pattern detected on workstation WS-07");
        addAlert("ALERT: Privilege escalation attempt by user guest_account");
        addAlert("ALERT: Firewall rule violation from subnet 10.0.2.0/24");
        addAlert("ALERT: Suspicious outbound traffic to known malicious IP");
    }
}
