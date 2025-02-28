package org.example.danceacademy.controller.dto;

import lombok.Data;

@Data
public class GetAllCategoriesRequest {
    private String categoryName;

    public GetAllCategoriesRequest(String categoryName) {
        this.categoryName = categoryName;
    }
}
