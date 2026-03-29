package com.teambridge.teambridge_backend.dto.response;

import com.teambridge.teambridge_backend.entity.TypeNotification;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class NotificationDTO {
    private Long id;
    private String titre;
    private String message;
    private TypeNotification type;
    private String lien;
    private Boolean lu;
    private LocalDateTime dateCreation;
}