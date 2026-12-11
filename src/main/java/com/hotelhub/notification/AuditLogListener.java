package com.hotelhub.notification;

public class AuditLogListener implements BookingListener {
    private final AuditLog auditLog;

    public AuditLogListener(AuditLog auditLog) {
        this.auditLog = auditLog;
    }

    @Override
    public void onEvent(BookingEvent event) {
        auditLog.record(event.describe());
    }
}