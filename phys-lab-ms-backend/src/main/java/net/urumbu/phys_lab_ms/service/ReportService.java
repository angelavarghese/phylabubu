package net.urumbu.phys_lab_ms.service;

import java.util.Map;

public interface ReportService {
    
    Map<String, Object> getSessionAnalytics(Long sessionId);
    
    Map<String, Object> getBatchAnalytics(Long batchId);
}
