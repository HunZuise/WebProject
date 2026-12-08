package com.example.expensetracker.service;

import com.example.expensetracker.dto.*;
import com.example.expensetracker.exception.NotFoundException;
import com.example.expensetracker.model.Category;
import com.example.expensetracker.model.Expense;
import com.example.expensetracker.repository.CategoryRepository;
import com.example.expensetracker.repository.ExpenseRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ExpenseService {

    private final ExpenseRepository expenses;
    private final CategoryRepository categories;

    public ExpenseService(ExpenseRepository expenses, CategoryRepository categories) {
        this.expenses = expenses;
        this.categories = categories;
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> findAll() {
        return expenses.findAllWithCategory().stream().map(ExpenseResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ExpenseResponse findById(Long id) {
        return ExpenseResponse.from(getOrThrow(id));
    }

    public ExpenseResponse create(ExpenseRequest req) {
        Expense e = new Expense();
        apply(e, req);
        return ExpenseResponse.from(expenses.save(e));
    }

    public ExpenseResponse update(Long id, ExpenseRequest req) {
        Expense e = getOrThrow(id);
        apply(e, req);
        return ExpenseResponse.from(e);
    }

    public void delete(Long id) {
        expenses.delete(getOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<CategoryTotal> totalsByCategory() {
        return expenses.totalsByCategory();
    }

    private Expense getOrThrow(Long id) {
        return expenses.findById(id).orElseThrow(() -> new NotFoundException("Expense " + id + " not found"));
    }

    private void apply(Expense e, ExpenseRequest req) {
        Category c = categories.findById(req.categoryId())
                .orElseThrow(() -> new NotFoundException("Category " + req.categoryId() + " not found"));
        e.setTitle(req.title().trim());
        e.setAmount(req.amount());
        e.setDate(req.date());
        e.setCategory(c);
    }
}
