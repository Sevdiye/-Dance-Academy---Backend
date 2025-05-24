package org.example.danceacademy.controller.dto.membership;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetAllMembershipsResponse {
    private Long id;
    private String name;
    private Double price;
}
