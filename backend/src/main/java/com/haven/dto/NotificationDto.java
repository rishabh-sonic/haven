package com.haven.dto;

import com.haven.model.Notification;
import lombok.Data;

import java.time.Instant;

@Data
public class NotificationDto {
    private Long id;
    private UserDto actor;
    private String type;
    private String entityType;
    private Long entityId;
    private String message;
    private boolean read;
    private Instant createdAt;

    public static NotificationDto from(Notification n) {
        NotificationDto dto = new NotificationDto();
        dto.setId(n.getId());
        if (n.getActor() != null) dto.setActor(UserDto.from(n.getActor()));
        dto.setType(n.getType());
        dto.setEntityType(n.getEntityType());
        dto.setEntityId(n.getEntityId());
        dto.setMessage(n.getMessage());
        dto.setRead(n.isReadFlag());
        dto.setCreatedAt(n.getCreatedAt());
        return dto;
    }
}
