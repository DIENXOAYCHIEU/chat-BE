package com.dienxoaychieu.chat.modules.user.dtos.room.member;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomUpdateMemberRequest {

    @NotNull(message = "ID phòng không được để trống")
    private Long roomId;

    @Builder.Default
    private List<Long> addMemberIds = new ArrayList<>();

    @Builder.Default
    private List<Long> removeMemberIds = new ArrayList<>();
}
