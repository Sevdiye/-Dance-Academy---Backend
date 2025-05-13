package org.example.danceacademy.controller.dto;

import lombok.Data;

@Data
public class CreateMembershipRequest {
    private String name;
    private Double price;
}