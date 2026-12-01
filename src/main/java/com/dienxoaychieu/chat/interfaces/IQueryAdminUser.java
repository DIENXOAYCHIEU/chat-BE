package com.dienxoaychieu.chat.interfaces;

import com.dienxoaychieu.chat.dtos.admin.user.AdminUserDetailResponse;
import com.dienxoaychieu.chat.dtos.admin.user.AdminUserFilterRequest;
import com.dienxoaychieu.chat.dtos.admin.user.AdminUserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IQueryAdminUser {

    Page<AdminUserResponse> getUsers(AdminUserFilterRequest filter, Pageable pageable);

    AdminUserDetailResponse getUserDetail(Long userId);
}