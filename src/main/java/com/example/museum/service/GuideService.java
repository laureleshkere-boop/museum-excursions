package com.example.museum.service;

import com.example.museum.model.Guide;
import com.example.museum.repository.GuideRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GuideService {

    private final GuideRepository guideRepository;

    public GuideService(GuideRepository guideRepository) {
        this.guideRepository = guideRepository;
    }

    @Transactional(readOnly = true)
    public List<Guide> findAll() {
        return guideRepository.findAllByOrderByLastNameAscFirstNameAsc();
    }
}
