package org.example.danceacademy.business;

import org.example.danceacademy.domain.DanceClass;

import java.util.List;

public interface DanceClassService {
    DanceClass create(DanceClass danceClass);
    DanceClass update(Long id, DanceClass updatedClass);
    List<DanceClass> getAll();
    DanceClass getById(Long id);
    void cancel(Long id);

}
