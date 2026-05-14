public class SecurityAlert {
    private String alertId;
    private String alertType;
    private String message;
    private String severity;     // CRITICAL, HIGH, MEDIUM, LOW
    private String timestamp;

    public SecurityAlert(String alertId, String rawMessage) {
        this.alertId   = alertId;
        this.alertType = extractAlertType(rawMessage);
        this.message   = rawMessage;
        this.severity  = determineSeverity(rawMessage);
        this.timestamp = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                              .format(new java.util.Date());
    }

    // Task 1 – extract alert type using substring()
    private String extractAlertType(String raw) {
        int start = raw.indexOf("ALERT:") >= 0 ? raw.indexOf("ALERT:") + 6 : 0;
        int end   = raw.indexOf(" ", start + 1);
        if (end < 0) end = raw.length();
        return raw.substring(start, end).trim();
    }

    private String determineSeverity(String msg) {
        String lo = msg.toLowerCase();
        if (lo.contains("critical") || lo.contains("breach") || lo.contains("ransomware"))
            return "CRITICAL";
        if (lo.contains("intrusion") || lo.contains("ddos") || lo.contains("privilege"))
            return "HIGH";
        if (lo.contains("suspicious") || lo.contains("malware") || lo.contains("phishing"))
            return "MEDIUM";
        return "LOW";
    }

    // Task 5 – format with StringBuffer
    public String getFormattedMessage() {
        StringBuffer sb = new StringBuffer();
        sb.append("[").append(alertId).append("] ");
        sb.append("[").append(severity).append("] ");
        sb.append("[").append(timestamp).append("] ");
        sb.append("Type: ").append(alertType).append(" | ");
        sb.append("Msg: ").append(message);
        return sb.toString();
    }

    // Getters
    public String getAlertId()   { return alertId;   }
    public String getAlertType() { return alertType; }
    public String getMessage()   { return message;   }
    public String getSeverity()  { return severity;  }
    public String getTimestamp() { return timestamp; }
}
