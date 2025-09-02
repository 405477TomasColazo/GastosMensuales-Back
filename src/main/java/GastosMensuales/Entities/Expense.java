package GastosMensuales.Entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "Expenses")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Expense {
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    private String id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "expense_type")
    private ExpenseType type;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "payment_method")
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Coin currency;

    private Integer installments = 1;

    @Column(nullable = false)
    private Double amount;

    @Column(nullable = false, name = "expense_date")
    private LocalDateTime expenseDate;

    @PrePersist
    public void setDefaultValues() {
        if (expenseDate == null) {
            expenseDate = LocalDateTime.now();
        }
    }
}
