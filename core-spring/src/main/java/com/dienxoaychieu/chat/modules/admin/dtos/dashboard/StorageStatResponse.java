package com.dienxoaychieu.chat.modules.admin.dtos.dashboard;

import lombok.Builder;

@Builder
public record StorageStatResponse(
        long totalFiles,
        long totalSizeBytes,
        long imageCount,
        long imageSizeBytes,
        long videoCount,
        long videoSizeBytes,
        long documentCount,
        long documentSizeBytes
) {}