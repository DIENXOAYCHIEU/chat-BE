package com.dienxoaychieu.chat.modules.admin.interfaces;

import com.dienxoaychieu.chat.modules.admin.dtos.user.AdminUserDetailResponse;
import com.dienxoaychieu.chat.modules.admin.dtos.user.AdminUserFilterRequest;
import com.dienxoaychieu.chat.modules.admin.dtos.user.AdminUserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IQueryAdminUser {

    Page<AdminUserResponse> getUsers(AdminUserFilterRequest filter, Pageable pageable);

    AdminUserDetailResponse getUserDetail(Long userId);
}