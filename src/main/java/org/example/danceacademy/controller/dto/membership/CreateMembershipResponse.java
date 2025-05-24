package org.example.danceacademy.controller.dto.membership;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateMembershipResponse {
    private Long id;
    private String name;
    private Double price;
}