package com.dienxoaychieu.chat.dtos.admin.dashboard;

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