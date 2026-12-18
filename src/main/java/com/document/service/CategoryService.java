package com.document.service;

import com.document.model.Category;
import com.document.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> findAllActive() {
        return categoryRepository.findByActiveTrueOrderByNameAsc();
    }

    public Category getByIdOrNull(Long id) {
        if (id == null) return null;
        return categoryRepository.findById(id).orElse(null);
    }

    @Transactional
    public Category save(String name, String description, Long parentId) {
        Category parent = getByIdOrNull(parentId);
        Category category = categoryRepository.findByNameIgnoreCase(name.trim())
                .orElse(new Category());
        category.setName(name.trim());
        category.setDescription(description);
        category.setParent(parent);
        category.setActive(true);
        return categoryRepository.save(category);
    }

    @Transactional
    public void softDelete(Long id) {
        categoryRepository.findById(id).ifPresent(cat -> {
            cat.setActive(false);
            categoryRepository.save(cat);
        });
    }
}
