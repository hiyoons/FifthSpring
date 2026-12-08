package com.example.FifthSpring.dto;

import com.example.FifthSpring.model.HashTag;
import lombok.Builder;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
@Builder
public class ShortPlayListDto {

    private Long id;


    private String address; //지역
    private double latitude;
    private double longitude;

    private Date created;
    private Date updated;
    private List<HashTag> tagList;
}
