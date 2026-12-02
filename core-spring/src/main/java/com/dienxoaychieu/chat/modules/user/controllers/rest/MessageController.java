package com.dienxoaychieu.chat.modules.user.controllers.rest;

import com.dienxoaychieu.chat.common.dtos.SuccessResponse;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageCreateRequest;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.common.interfaces.ICreate;
import com.dienxoaychieu.chat.common.interfaces.IDelete;
import com.dienxoaychieu.chat.modules.user.interfaces.IQueryMessage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/messages")
@RequiredArgsConstructor
public class MessageController {

    private final ICreate<MessageResponse, MessageCreateRequest> messageCreateService;
    private final IQueryMessage messageQueryService;
    private final IDelete<MessageResponse, Long> messageDeleteService;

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

    @DeleteMapping("/{messageId}")
    public ResponseEntity<SuccessResponse<MessageResponse>> deleteMessage(@PathVariable Long messageId) {
        MessageResponse deletedMessage = messageDeleteService.delete(messageId);
        return ResponseEntity.ok(SuccessResponse.success("Thu hồi tin nhắn thành công", deletedMessage));
    }
}
