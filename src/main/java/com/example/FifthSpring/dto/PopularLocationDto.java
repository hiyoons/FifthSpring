package com.example.FifthSpring.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PopularLocationDto {
    private String location;
    private Long count;
}
