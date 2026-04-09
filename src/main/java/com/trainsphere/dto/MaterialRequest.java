package com.trainsphere.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MaterialRequest {

    @NotNull(message = "Workshop is required")
    private Long workshopId;

    @NotBlank(message = "Title is required")
    private String title;

    private String fileUrl;
}
