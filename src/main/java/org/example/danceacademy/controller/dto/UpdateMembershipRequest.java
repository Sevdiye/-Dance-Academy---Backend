package org.example.danceacademy.controller.dto;

import lombok.Data;

@Data
public class UpdateMembershipRequest {
    private String name;
    private Double price;
}