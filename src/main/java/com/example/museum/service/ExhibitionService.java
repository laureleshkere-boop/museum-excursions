package com.example.museum.service;

import com.example.museum.model.Exhibition;
import com.example.museum.repository.ExhibitionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ExhibitionService {

    private final ExhibitionRepository exhibitionRepository;

    public ExhibitionService(ExhibitionRepository exhibitionRepository) {
        this.exhibitionRepository = exhibitionRepository;
    }

    @Transactional(readOnly = true)
    public List<Exhibition> findAll() {
        return exhibitionRepository.findAllByOrderByNameAsc();
    }
}
