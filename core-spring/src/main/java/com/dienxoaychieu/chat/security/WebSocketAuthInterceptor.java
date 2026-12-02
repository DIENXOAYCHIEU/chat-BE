package com.dienxoaychieu.chat.security;

import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import com.dienxoaychieu.chat.core.websocket.WebSocketDestinations;
import java.security.Principal;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        prefix = "app.realtime",
        name = "spring-ws-enabled",
        havingValue = "true",
        matchIfMissing = true
)
@RequiredArgsConstructor
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final Pattern ROOM_MESSAGES_DESTINATION = Pattern.compile("^/topic/rooms\\.(\\d+)$");
    private static final Pattern ROOM_TYPING_DESTINATION = Pattern.compile("^/app/rooms/(\\d+)/typing$");

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final RoomDetailRepository roomDetailRepository;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }

        if (StompCommand.CONNECT.equals(accessor.getCommand())
                || "STOMP".equals(accessor.getCommand().name())) {
            authenticate(accessor, message);
        } else if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            authorizeSubscription(accessor, message);
        } else if (StompCommand.SEND.equals(accessor.getCommand())) {
            authorizeSend(accessor, message);
        }

        return message;
    }

    private void authenticate(StompHeaderAccessor accessor, Message<?> message) {
        String authorization = accessor.getFirstNativeHeader(AUTHORIZATION_HEADER);
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw deliveryException(message, "Thiếu access token cho kết nối WebSocket.");
        }

        String token = authorization.substring(7).trim();
        if (token.isEmpty() || !jwtService.isValid(token)) {
            throw deliveryException(message, "Access token WebSocket không hợp lệ hoặc đã hết hạn.");
        }

        String username = jwtService.extractUsername(token);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> deliveryException(message, "Tài khoản WebSocket không tồn tại hoặc đã bị khóa."));
        if (jwtService.extractRole(token) == null) {
            throw deliveryException(message, "Chỉ access token mới được dùng để kết nối WebSocket.");
        }

        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                username,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
        accessor.setUser(authentication);
    }

    private void authorizeSubscription(StompHeaderAccessor accessor, Message<?> message) {
        Principal principal = accessor.getUser();
        if (principal == null) {
            throw deliveryException(message, "Cần xác thực trước khi đăng ký kênh WebSocket.");
        }

        String destination = accessor.getDestination();
        if (WebSocketDestinations.USER_NOTIFICATIONS_SUBSCRIPTION.equals(destination)
                || WebSocketDestinations.GLOBAL_NOTIFICATIONS.equals(destination)
                || WebSocketDestinations.PRESENCE.equals(destination)) {
            return;
        }

        Matcher roomDestination = destination == null
                ? null
                : ROOM_MESSAGES_DESTINATION.matcher(destination);
        if (roomDestination != null && roomDestination.matches()) {
            verifyRoomMembership(principal, roomDestination.group(1), message);
            return;
        }

        throw deliveryException(message, "Không có quyền đăng ký kênh WebSocket này.");
    }

    private void authorizeSend(StompHeaderAccessor accessor, Message<?> message) {
        Principal principal = accessor.getUser();
        if (principal == null) {
            throw deliveryException(message, "Cần xác thực trước khi gửi tín hiệu WebSocket.");
        }

        String destination = accessor.getDestination();
        Matcher typingDestination = destination == null
                ? null
                : ROOM_TYPING_DESTINATION.matcher(destination);
        if (typingDestination != null && typingDestination.matches()) {
            verifyRoomMembership(principal, typingDestination.group(1), message);
            return;
        }

        throw deliveryException(message, "Gửi dữ liệu qua WebSocket không được hỗ trợ; hãy dùng REST API.");
    }

    private void verifyRoomMembership(Principal principal, String rawRoomId, Message<?> message) {
        Long roomId;
        try {
            roomId = Long.valueOf(rawRoomId);
        } catch (NumberFormatException exception) {
            throw deliveryException(message, "ID phòng không hợp lệ.");
        }

        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> deliveryException(message, "Tài khoản WebSocket không tồn tại."));
        if (!roomDetailRepository.existsByRoomIdAndUserId(roomId, user.getId())) {
            throw deliveryException(message, "Bạn không phải thành viên của phòng chat này.");
        }
    }

    private MessageDeliveryException deliveryException(Message<?> message, String description) {
        return new MessageDeliveryException(message, description);
    }
}
