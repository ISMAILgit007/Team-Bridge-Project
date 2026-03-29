package com.teambridge.teambridge_backend.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BudgetSuiviDTO {
    private Long projetId;
    private String projetNom;
    private Double budgetPrevu;
    private Double budgetConsomme;
    private Double budgetRestant;
    private Double pourcentageConsomme;
    private Boolean alerte;
    private String messageAlerte;
}