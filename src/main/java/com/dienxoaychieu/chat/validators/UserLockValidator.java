package com.dienxoaychieu.chat.validators;

import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.interfaces.IValidate;
import com.dienxoaychieu.chat.repositories.UserRepository;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class UserLockValidator implements IValidate<User> {

    private final UserRepository userRepository;

    private static final DateTimeFormatter LOCK_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");

    @Override
    @Transactional
    public void validate(User user) {
        if (user == null || !user.isLocked()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        // Tự động mở khóa nếu đã qua thời điểm lockedUntil
        if (user.getLockedUntil() != null && user.getLockedUntil().isBefore(now)) {
            user.setLocked(false);
            user.setLockedUntil(null);
            user.setLockReason(null);
            userRepository.save(user);
            return;
        }

        String reason = (user.getLockReason() != null && !user.getLockReason().isBlank())
                ? user.getLockReason()
                : "Vi phạm tiêu chuẩn cộng đồng";

        String durationInfo = (user.getLockedUntil() != null)
                ? " đến " + user.getLockedUntil().format(LOCK_TIME_FORMATTER)
                : " vĩnh viễn";

        throw new ForbiddenException("Tài khoản của bạn đã bị khóa" + durationInfo + ". Lý do: " + reason);
    }
}