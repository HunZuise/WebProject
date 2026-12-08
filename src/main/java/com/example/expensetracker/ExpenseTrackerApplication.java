package com.example.expensetracker;

import com.example.expensetracker.model.Category;
import com.example.expensetracker.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ExpenseTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExpenseTrackerApplication.class, args);
    }

    /** Seeds a few fictional categories on first start. */
    @Bean
    CommandLineRunner seed(CategoryRepository categories) {
        return args -> {
            if (categories.count() == 0) {
                for (String name : new String[]{"Food", "Transport", "Study", "Fun"}) {
                    categories.save(new Category(name));
                }
            }
        };
    }
}
