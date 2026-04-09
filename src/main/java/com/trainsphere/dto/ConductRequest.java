package com.trainsphere.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ConductRequest {

    @NotBlank(message = "Meeting link is required")
    private String meetLink;
}
