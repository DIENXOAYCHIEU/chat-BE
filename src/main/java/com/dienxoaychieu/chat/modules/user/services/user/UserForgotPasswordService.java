package com.dienxoaychieu.chat.modules.user.services.user;

import com.dienxoaychieu.chat.modules.user.dtos.auth.ForgotPasswordRequest;
import com.dienxoaychieu.chat.core.entities.PasswordResetToken;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.interfaces.IMail;
import com.dienxoaychieu.chat.common.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.repositories.PasswordResetTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service("userForgotPasswordService")
@RequiredArgsConstructor
public class UserForgotPasswordService implements IUpdate<String, ForgotPasswordRequest> {

    private final IBaseUserService userQueryService;
    private final PasswordResetTokenRepository tokenRepository;
    private final IMail mailService;

    @Value("${app.security.reset-password.expiration-minutes:5}")
    private long expirationMinutes;

	@Override
	@Transactional
	public String update(ForgotPasswordRequest request) {
	    User user = userQueryService.findByEmail(request.getEmail());

	    PasswordResetToken resetToken = tokenRepository.findByUser(user)
	            .orElse(PasswordResetToken.builder().user(user).build());

	    if (resetToken.getExpiryDate() != null) {
	        LocalDateTime createdTime = resetToken.getExpiryDate().minusMinutes(expirationMinutes);
	        if (createdTime.plusSeconds(60).isAfter(LocalDateTime.now())) {
	            throw new BadRequestException("Vui lòng đợi 60 giây trước khi yêu cầu gửi lại mã OTP");
	        }
	    }

	    String otp = mailService.generateOtp();
	    resetToken.setToken(otp);
	    resetToken.setExpiryDate(LocalDateTime.now().plusMinutes(expirationMinutes));

	    tokenRepository.save(resetToken);

	    mailService.sendOtpEmail(user.getEmail(), otp, expirationMinutes);

	    return "Đã gửi mã OTP đặt lại mật khẩu qua email";
	}

}
