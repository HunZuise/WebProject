package com.example.expensetracker.dto;

import java.math.BigDecimal;

/** One bar of the chart: total spending for a category. */
public record CategoryTotal(String categoryName, BigDecimal total) {}
