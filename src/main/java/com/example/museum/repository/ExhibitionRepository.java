package com.example.museum.repository;

import com.example.museum.model.Exhibition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExhibitionRepository extends JpaRepository<Exhibition, Long> {

    /** Spring Data сам строит запрос по имени метода. */
    List<Exhibition> findAllByOrderByNameAsc();
}
