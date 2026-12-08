package com.dienxoaychieu.chat.modules.audit.api.mapper;

import com.dienxoaychieu.chat.modules.audit.api.dto.response.AdminAuditLogResponse;
import com.dienxoaychieu.chat.modules.audit.domain.entity.AdminAuditLog;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

// Chuyển đổi thực thể AdminAuditLog sang AdminAuditLogResponse DTO
@Component
@RequiredArgsConstructor
public class AdminAuditLogMapper {

    private final ModelMapper modelMapper;

    // Chuyển đổi thực thể AdminAuditLog sang AdminAuditLogResponse DTO
    public AdminAuditLogResponse toResponse(AdminAuditLog log) {
        if (log == null) {
            return null;
        }
        AdminAuditLogResponse response = modelMapper.map(log, AdminAuditLogResponse.class);
        if (log.getActor() != null) {
            response.setActorId(log.getActor().getId());
        }
        return response;
    }

    public Page<AdminAuditLogResponse> toResponsePage(Page<AdminAuditLog> page) {
        return page.map(this::toResponse);
    }
}
