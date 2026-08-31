package com.incidenciascantillana.service.impl;

import com.incidenciascantillana.entities.Category;
import com.incidenciascantillana.repository.CategoryRepository;
import com.incidenciascantillana.repository.IncidenceRepository;
import com.incidenciascantillana.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private IncidenceRepository incidenceRepository;

    @Override
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    @Override
    @Transactional
    public Category save(Category category) {
        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    public Category update(Integer id, Category category) {
        Category existing = categoryRepository.findById(id).orElseThrow();
        existing.setName(category.getName());
        return categoryRepository.save(existing);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        incidenceRepository.setCategoryNullByCategoryId(id);
        categoryRepository.deleteById(id);
    }
}
