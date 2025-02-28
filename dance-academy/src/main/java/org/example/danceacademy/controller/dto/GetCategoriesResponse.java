package org.example.danceacademy.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.example.danceacademy.domain.Category;
import java.util.List;

@Data
@AllArgsConstructor
public class GetCategoriesResponse {
    private List<Category> categories;
}
