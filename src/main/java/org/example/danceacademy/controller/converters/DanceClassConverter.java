package org.example.danceacademy.controller.converters;

import org.example.danceacademy.controller.dto.danceClass.*;
import org.example.danceacademy.domain.Category;
import org.example.danceacademy.domain.DanceClass;

public final class DanceClassConverter {

    private DanceClassConverter() {
    }

    public static DanceClass createRequestToDanceClass(CreateDanceClassRequest request) {
        return new DanceClass(
                null,
                request.getName(),
                request.getStartTime(),
                request.getEndTime(),
                request.getCapacity(),
                new Category(request.getCategoryId(), null) // only ID needed for creation
        );
    }

    public static CreateDanceClassResponse danceClassToCreateResponse(DanceClass danceClass) {
        return new CreateDanceClassResponse(
                danceClass.getId(),
                danceClass.getName(),
                danceClass.getStartTime(),
                danceClass.getEndTime(),
                danceClass.getCapacity(),
                danceClass.getCategory().getId(),
                danceClass.getCategory().getName()
        );
    }

    public static DanceClass updateRequestToDanceClass(UpdateDanceClassRequest request) {
        return new DanceClass(
                request.getId(),
                request.getName(),
                request.getStartTime(),
                request.getEndTime(),
                request.getCapacity(),
                new Category(request.getCategoryId(), null)
        );
    }

    public static GetDanceClassResponse toGetResponse(DanceClass danceClass) {
        return new GetDanceClassResponse(
                danceClass.getId(),
                danceClass.getName(),
                danceClass.getStartTime(),
                danceClass.getEndTime(),
                danceClass.getCapacity(),
                danceClass.getCategory().getId(),
                danceClass.getCategory().getName()
        );
    }

    public static GetAllDanceClassesResponse toGetAllResponse(DanceClass danceClass) {
        return new GetAllDanceClassesResponse(
                danceClass.getId(),
                danceClass.getName(),
                danceClass.getStartTime(),
                danceClass.getEndTime(),
                danceClass.getCapacity(),
                danceClass.getCategory().getId(),
                danceClass.getCategory().getName()
        );
    }
}
