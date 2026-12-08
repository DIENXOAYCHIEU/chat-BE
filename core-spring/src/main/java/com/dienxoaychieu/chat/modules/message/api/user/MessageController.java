package com.dienxoaychieu.chat.modules.message.api.user;

import com.dienxoaychieu.chat.modules.message.api.dto.request.MessageCreateRequest;
import com.dienxoaychieu.chat.modules.message.api.dto.request.MessageForwardRequest;
import com.dienxoaychieu.chat.modules.message.api.dto.response.MessageReactionEventPayload;
import com.dienxoaychieu.chat.modules.message.api.dto.request.MessageReactionRequest;
import com.dienxoaychieu.chat.modules.message.api.dto.response.MessageResponse;
import com.dienxoaychieu.chat.modules.message.api.dto.request.MessageUpdateRequest;
import com.dienxoaychieu.chat.modules.message.application.service.MessageForwardService;
import com.dienxoaychieu.chat.modules.message.application.service.MessageQueryService;
import com.dienxoaychieu.chat.modules.message.application.service.MessageReactionService;
import com.dienxoaychieu.chat.common.web.SuccessResponse;
import com.dienxoaychieu.chat.common.usecase.CreateUseCase;
import com.dienxoaychieu.chat.common.usecase.DeleteUseCase;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Tiếp nhận API gửi, sửa, xóa, chuyển tiếp, thả cảm xúc và tìm kiếm tin nhắn
@RestController
@RequestMapping("/api/v1/messages")
@RequiredArgsConstructor
public class MessageController {

    private final CreateUseCase<MessageResponse, MessageCreateRequest> messageCreateService;
    private final UpdateUseCase<MessageResponse, MessageUpdateRequest> messageUpdateService;
    private final MessageQueryService messageQueryService;
    private final DeleteUseCase<MessageResponse, Long> messageDeleteService;
    private final MessageReactionService messageReactionService;
    private final MessageForwardService messageForwardService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SuccessResponse<MessageResponse>> sendMultipartMessage(
            @Valid @ModelAttribute MessageCreateRequest request
    ) {
        return createMessageResponse(request);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse<MessageResponse>> sendTextMessage(
            @Valid @RequestBody MessageCreateRequest request
    ) {
        return createMessageResponse(request);
    }

    private ResponseEntity<SuccessResponse<MessageResponse>> createMessageResponse(MessageCreateRequest request) {
        MessageResponse response = messageCreateService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(SuccessResponse.created("Gửi tin nhắn thành công", response));
    }

    @GetMapping("/room/{roomId}")
    public ResponseEntity<SuccessResponse<Page<MessageResponse>>> getMessagesByRoom(
            @PathVariable Long roomId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<MessageResponse> messages = messageQueryService.getMessagesByRoom(roomId, pageable);
        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách tin nhắn thành công", messages));
    }

    @GetMapping("/room/{roomId}/search")
    public ResponseEntity<SuccessResponse<Page<MessageResponse>>> searchMessagesInRoom(
            @PathVariable Long roomId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<MessageResponse> messages = messageQueryService.searchMessagesInRoom(roomId, keyword, pageable);
        return ResponseEntity.ok(SuccessResponse.success("Tìm kiếm tin nhắn thành công", messages));
    }

    // Chỉnh sửa nội dung tin nhắn văn bản trong thời hạn cho phép
    @PatchMapping("/{messageId}")
    public ResponseEntity<SuccessResponse<MessageResponse>> updateMessage(
            @PathVariable Long messageId,
            @Valid @RequestBody MessageUpdateRequest request
    ) {
        request.setMessageId(messageId);
        MessageResponse updated = messageUpdateService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Chỉnh sửa tin nhắn thành công", updated));
    }

    // Thả hoặc gỡ cảm xúc (emoji) trên một tin nhắn
    @PostMapping("/{messageId}/reactions")
    public ResponseEntity<SuccessResponse<MessageReactionEventPayload>> toggleReaction(
            @PathVariable Long messageId,
            @Valid @RequestBody MessageReactionRequest request
    ) {
        MessageReactionEventPayload result = messageReactionService.toggleReaction(messageId, request);
        return ResponseEntity.ok(SuccessResponse.success("Cập nhật cảm xúc thành công", result));
    }

    // Chuyển tiếp tin nhắn sang một hoặc nhiều phòng chat khác
    @PostMapping("/{messageId}/forward")
    public ResponseEntity<SuccessResponse<List<MessageResponse>>> forwardMessage(
            @PathVariable Long messageId,
            @Valid @RequestBody MessageForwardRequest request
    ) {
        List<MessageResponse> forwarded = messageForwardService.forward(messageId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(SuccessResponse.created("Chuyển tiếp tin nhắn thành công", forwarded));
    }

    @DeleteMapping("/{messageId}")
    public ResponseEntity<SuccessResponse<MessageResponse>> deleteMessage(@PathVariable Long messageId) {
        MessageResponse deletedMessage = messageDeleteService.delete(messageId);
        return ResponseEntity.ok(SuccessResponse.success("Thu hồi tin nhắn thành công", deletedMessage));
    }
}
