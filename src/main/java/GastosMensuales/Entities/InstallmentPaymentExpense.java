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
@DiscriminatorValue("INSTALLMENT")
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@SuperBuilder
public class InstallmentPaymentExpense extends Expense {
    
    @Column(nullable = false, name = "total_installments")
    private Integer totalInstallments;
    
    @Column(name = "installments_paid")
    private Integer installmentsPaid = 0;
    
    @Column(name = "installment_amount")
    private Double installmentAmount;
    
    @Column(name = "next_payment_date")
    private LocalDateTime nextPaymentDate;
    
    @Column(name = "first_payment_date")
    private LocalDateTime firstPaymentDate;
    
    @Column(name = "is_fully_paid")
    private Boolean isFullyPaid = false;
    
    @PrePersist
    @Override
    public void setDefaultValues() {
        super.setDefaultValues();
        if (installmentsPaid == null) {
            installmentsPaid = 0;
        }
        if (installmentAmount == null && totalInstallments != null) {
            installmentAmount = getAmount() / totalInstallments;
        }
        if (firstPaymentDate == null) {
            // Primera cuota el mes que viene
            firstPaymentDate = getExpenseDate().plusMonths(1);
        }
        if (nextPaymentDate == null) {
            nextPaymentDate = firstPaymentDate;
        }
        if (isFullyPaid == null) {
            isFullyPaid = false;
        }
    }
    
    public void payInstallment() {
        if (installmentsPaid < totalInstallments) {
            installmentsPaid++;
            if (installmentsPaid.equals(totalInstallments)) {
                isFullyPaid = true;
                nextPaymentDate = null;
            } else {
                nextPaymentDate = nextPaymentDate.plusMonths(1);
            }
        }
    }
    
    public Double getRemainingAmount() {
        return installmentAmount * (totalInstallments - installmentsPaid);
    }
}