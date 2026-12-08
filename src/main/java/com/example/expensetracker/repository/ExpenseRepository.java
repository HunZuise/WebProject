package com.example.expensetracker.repository;

import com.example.expensetracker.dto.CategoryTotal;
import com.example.expensetracker.model.Expense;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    boolean existsByCategoryId(Long categoryId);

    @Query("select e from Expense e join fetch e.category order by e.date desc, e.id desc")
    List<Expense> findAllWithCategory();

    // Aggregate: SUM(amount) grouped by category
    @Query("""
           select new com.example.expensetracker.dto.CategoryTotal(c.name, sum(e.amount))
           from Expense e join e.category c
           group by c.name
           order by sum(e.amount) desc
           """)
    List<CategoryTotal> totalsByCategory();
}
