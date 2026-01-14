package GastosMensuales.Controllers;

import GastosMensuales.Dtos.ExpenseDto;
import GastosMensuales.Entities.Expense;
import GastosMensuales.Services.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/expenses")
@CrossOrigin("*")
@RequiredArgsConstructor
public class ExpenseController {
    private final ExpenseService expenseService;

    @GetMapping
    public ResponseEntity<List<ExpenseDto>> getAllExpenses() {
        return ResponseEntity.ok(expenseService.getAllExpenses());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExpenseDto> getExpenseById(@PathVariable String id) {
        Optional<ExpenseDto> expense = expenseService.getExpenseById(id);
        return expense.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Expense> createExpense(@RequestBody ExpenseDto expenseDto) {
        return ResponseEntity.ok(expenseService.addExpense(expenseDto));
    }

    // Endpoints específicos por tipo de pago
    @GetMapping("/immediate")
    public ResponseEntity<List<ExpenseDto>> getImmediatePaymentExpenses() {
        return ResponseEntity.ok(expenseService.getImmediatePaymentExpenses());
    }

    @GetMapping("/installments")
    public ResponseEntity<List<ExpenseDto>> getInstallmentPaymentExpenses() {
        return ResponseEntity.ok(expenseService.getInstallmentPaymentExpenses());
    }

    @GetMapping("/subscriptions")
    public ResponseEntity<List<ExpenseDto>> getSubscriptionExpenses() {
        return ResponseEntity.ok(expenseService.getSubscriptionExpenses());
    }

    // Endpoints para manejo de cuotas
    @GetMapping("/installments/pending")
    public ResponseEntity<List<ExpenseDto>> getPendingInstallments() {
        return ResponseEntity.ok(expenseService.getPendingInstallments());
    }

    @PostMapping("/installments/{id}/pay")
    public ResponseEntity<ExpenseDto> payInstallment(@PathVariable String id) {
        try {
            ExpenseDto expense = expenseService.payInstallment(id);
            return ResponseEntity.ok(expense);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Endpoints para manejo de suscripciones
    @GetMapping("/subscriptions/due")
    public ResponseEntity<List<ExpenseDto>> getDueSubscriptions() {
        return ResponseEntity.ok(expenseService.getDueSubscriptions());
    }

    @PutMapping("/subscriptions/{id}/amount")
    public ResponseEntity<ExpenseDto> updateSubscriptionAmount(@PathVariable String id, @RequestParam Double newAmount) {
        try {
            ExpenseDto expense = expenseService.updateSubscriptionAmount(id, newAmount);
            return ResponseEntity.ok(expense);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/subscriptions/{id}/deactivate")
    public ResponseEntity<ExpenseDto> deactivateSubscription(@PathVariable String id) {
        try {
            ExpenseDto expense = expenseService.deactivateSubscription(id);
            return ResponseEntity.ok(expense);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
