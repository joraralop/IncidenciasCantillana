package com.incidenciascantillana.service;

import com.incidenciascantillana.entities.Category;
import java.util.List;

public interface CategoryService {
    List<Category> findAll();
    Category save(Category category);
    Category update(Integer id, Category category);
    void delete(Integer id);
}
