package GastosMensuales.Entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;


@Entity
@Table(name = "expenses")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "payment_type", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@SuperBuilder
public abstract class Expense {
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    private String id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "expense_type")
    private ExpenseType type;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Coin currency;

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
