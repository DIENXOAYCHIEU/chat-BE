package com.dienxoaychieu.chat.modules.user.application.port;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

// Cổng truy vấn trạng thái trực tuyến của người dùng (SOLID DIP)
public interface PresencePort {
    boolean isOnline(String username);

    LocalDateTime getLastSeen(String username);

    Map<String, PresenceSnapshot> getPresenceMap(Collection<String> usernames);

    <T> void applyPresence(
            Collection<T> items,
            Function<T, String> usernameExtractor,
            BiConsumer<T, PresenceSnapshot> applier
    );
}
