package GastosMensuales.Services;

import GastosMensuales.Dtos.ExpenseDto;
import GastosMensuales.Entities.Expense;
import GastosMensuales.Entities.ImmediatePaymentExpense;
import GastosMensuales.Entities.InstallmentPaymentExpense;
import GastosMensuales.Entities.SubscriptionExpense;
import GastosMensuales.Mappers.ExpenseMapper;
import GastosMensuales.Repositories.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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

    public Optional<ExpenseDto> getExpenseById(String id) {
        return expenseRepository.findById(id)
                .map(expenseMapper::toDto);
    }

    // Métodos específicos para InstallmentPaymentExpense
    public ExpenseDto payInstallment(String expenseId) {
        return expenseRepository.findById(expenseId)
                .filter(expense -> expense instanceof InstallmentPaymentExpense)
                .map(expense -> {
                    InstallmentPaymentExpense installmentExpense = (InstallmentPaymentExpense) expense;
                    installmentExpense.payInstallment();
                    expenseRepository.save(installmentExpense);
                    return expenseMapper.toDto(installmentExpense);
                })
                .orElseThrow(() -> new IllegalArgumentException("Installment expense not found"));
    }

    public List<ExpenseDto> getPendingInstallments() {
        return expenseRepository.findAll().stream()
                .filter(expense -> expense instanceof InstallmentPaymentExpense)
                .map(expense -> (InstallmentPaymentExpense) expense)
                .filter(expense -> !expense.getIsFullyPaid() && 
                        expense.getNextPaymentDate() != null &&
                        expense.getNextPaymentDate().isBefore(LocalDateTime.now()))
                .map(expenseMapper::toDto)
                .toList();
    }

    // Métodos específicos para SubscriptionExpense
    public ExpenseDto updateSubscriptionAmount(String expenseId, Double newAmount) {
        return expenseRepository.findById(expenseId)
                .filter(expense -> expense instanceof SubscriptionExpense)
                .map(expense -> {
                    SubscriptionExpense subscription = (SubscriptionExpense) expense;
                    subscription.updateAmount(newAmount);
                    expenseRepository.save(subscription);
                    return expenseMapper.toDto(subscription);
                })
                .orElseThrow(() -> new IllegalArgumentException("Subscription expense not found"));
    }

    public ExpenseDto deactivateSubscription(String expenseId) {
        return expenseRepository.findById(expenseId)
                .filter(expense -> expense instanceof SubscriptionExpense)
                .map(expense -> {
                    SubscriptionExpense subscription = (SubscriptionExpense) expense;
                    subscription.deactivate();
                    expenseRepository.save(subscription);
                    return expenseMapper.toDto(subscription);
                })
                .orElseThrow(() -> new IllegalArgumentException("Subscription expense not found"));
    }

    public List<ExpenseDto> getDueSubscriptions() {
        return expenseRepository.findAll().stream()
                .filter(expense -> expense instanceof SubscriptionExpense)
                .map(expense -> (SubscriptionExpense) expense)
                .filter(SubscriptionExpense::isDue)
                .map(expenseMapper::toDto)
                .toList();
    }

    // Métodos por tipo de pago
    public List<ExpenseDto> getImmediatePaymentExpenses() {
        return expenseRepository.findAll().stream()
                .filter(expense -> expense instanceof ImmediatePaymentExpense)
                .map(expenseMapper::toDto)
                .toList();
    }

    public List<ExpenseDto> getInstallmentPaymentExpenses() {
        return expenseRepository.findAll().stream()
                .filter(expense -> expense instanceof InstallmentPaymentExpense)
                .map(expenseMapper::toDto)
                .toList();
    }

    public List<ExpenseDto> getSubscriptionExpenses() {
        return expenseRepository.findAll().stream()
                .filter(expense -> expense instanceof SubscriptionExpense)
                .map(expenseMapper::toDto)
                .toList();
    }
}
