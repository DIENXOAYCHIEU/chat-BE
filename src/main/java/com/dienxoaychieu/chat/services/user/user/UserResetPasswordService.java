package com.dienxoaychieu.chat.services.user.user;

import com.dienxoaychieu.chat.dtos.auth.ResetPasswordRequest;
import com.dienxoaychieu.chat.entities.PasswordResetToken;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.BadRequestException;
import com.dienxoaychieu.chat.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import com.dienxoaychieu.chat.repositories.PasswordResetTokenRepository;
import com.dienxoaychieu.chat.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service("userResetPasswordService")
@RequiredArgsConstructor
public class UserResetPasswordService implements IUpdate<String, ResetPasswordRequest> {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public String update(ResetPasswordRequest request) {
        if (!request.getPassword().equals(request.getConfirmed())) {
            throw new BadRequestException("Mật khẩu xác nhận không khớp");
        }

        PasswordResetToken resetToken = tokenRepository.findByToken(request.getOtp())
                .orElseThrow(() -> new ResourceNotFoundException("OTP không hợp lệ hoặc không tồn tại"));

        if (resetToken.isExpired()) {
            tokenRepository.delete(resetToken);
            throw new BadRequestException("OTP đã hết hạn, vui lòng yêu cầu lại");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRefreshToken(null);
        user.setRefreshTokenExpiry(null);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        tokenRepository.delete(resetToken);

        return "Đặt lại mật khẩu thành công";
    }
}
