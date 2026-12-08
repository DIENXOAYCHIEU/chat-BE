package com.dienxoaychieu.chat.modules.moderation.api.user;

import com.dienxoaychieu.chat.modules.moderation.api.dto.request.ReportCreateRequest;
import com.dienxoaychieu.chat.modules.moderation.api.dto.response.ReportResponse;
import com.dienxoaychieu.chat.common.web.SuccessResponse;
import com.dienxoaychieu.chat.common.usecase.CreateUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Tiếp nhận API gửi báo cáo vi phạm từ người dùng
@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    @Qualifier("reportCreateService")
    private final CreateUseCase<ReportResponse, ReportCreateRequest> reportCreateService;

    // Gửi báo cáo vi phạm đối với tin nhắn, tài khoản hoặc phòng chat
    @PostMapping
    public ResponseEntity<SuccessResponse<ReportResponse>> createReport(
            @Valid @RequestBody ReportCreateRequest request
    ) {
        ReportResponse response = reportCreateService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(SuccessResponse.created("Đã gửi báo cáo vi phạm thành công", response));
    }
}
