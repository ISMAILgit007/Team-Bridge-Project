package com.teambridge.teambridge_backend.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CategorieStatDTO {
    private String categorie;
    private Long nombre;
}