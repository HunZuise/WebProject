package com.example.expensetracker.service;

import com.example.expensetracker.dto.CategoryRequest;
import com.example.expensetracker.exception.ConflictException;
import com.example.expensetracker.exception.NotFoundException;
import com.example.expensetracker.model.Category;
import com.example.expensetracker.repository.CategoryRepository;
import com.example.expensetracker.repository.ExpenseRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CategoryService {

    private final CategoryRepository categories;
    private final ExpenseRepository expenses;

    public CategoryService(CategoryRepository categories, ExpenseRepository expenses) {
        this.categories = categories;
        this.expenses = expenses;
    }

    public List<Category> findAll() { return categories.findAll(); }

    public Category create(CategoryRequest req) {
        String name = req.name().trim();
        if (categories.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Category '" + name + "' already exists");
        }
        return categories.save(new Category(name));
    }

    public void delete(Long id) {
        if (!categories.existsById(id)) throw new NotFoundException("Category " + id + " not found");
        if (expenses.existsByCategoryId(id)) {
            throw new ConflictException("Category is used by expenses; delete or move them first");
        }
        categories.deleteById(id);
    }
}
