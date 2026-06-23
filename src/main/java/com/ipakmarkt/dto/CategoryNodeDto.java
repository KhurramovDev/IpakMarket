package com.ipakmarkt.dto;

import lombok.Data;
import java.util.List;

@Data
public class CategoryNodeDto {
    private Long id;
    private String nameUz;
    private String nameRu;
    private String slug;
    private String icon3dUrl;
    private List<CategoryNodeDto> children;
}
