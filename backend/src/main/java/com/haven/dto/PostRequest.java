package com.haven.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PostRequest {

    @NotBlank
    @Size(min = 3, max = 300)
    private String title;

    @NotBlank
    private String body;
}
