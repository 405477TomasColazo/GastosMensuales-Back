package GastosMensuales.Entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("IMMEDIATE")
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@SuperBuilder
public class ImmediatePaymentExpense extends Expense {
    
    @Column(name = "payment_date")
    private LocalDateTime paymentDate;
    
    @Column(name = "is_funds_deducted")
    private Boolean isFundsDeducted = true;
    
    @Column(name = "payment_source")
    private String paymentSource; // "Efectivo", "Transferencia", "Débito", etc.
    
    @PrePersist
    @Override
    public void setDefaultValues() {
        super.setDefaultValues();
        if (paymentDate == null) {
            paymentDate = LocalDateTime.now();
        }
        if (isFundsDeducted == null) {
            isFundsDeducted = true;
        }
    }
}