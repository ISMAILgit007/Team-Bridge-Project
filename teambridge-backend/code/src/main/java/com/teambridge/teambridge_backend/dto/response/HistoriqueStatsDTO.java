package com.teambridge.teambridge_backend.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class HistoriqueStatsDTO {
    private Integer totalActions;
    private Integer actionsLast30Days;
    private Integer actionsToday;
    private Map<String, Long> actionsParType;
    private Map<String, Long> actionsParEntite;
    private Map<String, Long> topUtilisateurs;
}