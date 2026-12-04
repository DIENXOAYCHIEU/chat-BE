package com.dienxoaychieu.chat.modules.admin.dtos.dashboard;

import java.time.LocalDate;
import lombok.Builder;

@Builder
public record GrowthStatResponse(
        LocalDate date,
        long newUsers,
        long newMessages,
        long newRooms
) {}
