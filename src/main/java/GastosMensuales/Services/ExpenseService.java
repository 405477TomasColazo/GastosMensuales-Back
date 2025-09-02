package GastosMensuales.Services;

import GastosMensuales.Dtos.ExpenseDto;
import GastosMensuales.Entities.Expense;
import GastosMensuales.Mappers.ExpenseMapper;
import GastosMensuales.Repositories.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpenseService {
    private final ExpenseRepository expenseRepository;
    private final ExpenseMapper expenseMapper;

    public Expense addExpense(ExpenseDto expenseDto) {
        Expense expense = expenseMapper.toEntity(expenseDto);
        return expenseRepository.save(expense);
    }

    public List<ExpenseDto> getAllExpenses() {
        List<Expense> expenses = expenseRepository.findAll();
        return expenseMapper.toDtoList(expenses);
    }
}
