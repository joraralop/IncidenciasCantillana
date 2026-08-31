package com.incidenciascantillana.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.incidenciascantillana.entities.Category;

public interface CategoryRepository extends JpaRepository<Category, Integer> {

}
