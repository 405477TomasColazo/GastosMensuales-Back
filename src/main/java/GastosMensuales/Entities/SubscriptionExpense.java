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
@DiscriminatorValue("SUBSCRIPTION")
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@SuperBuilder
public class SubscriptionExpense extends Expense {
    
    @Column(name = "subscription_name")
    private String subscriptionName;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(name = "next_billing_date")
    private LocalDateTime nextBillingDate;
    
    @Column(name = "billing_cycle_months")
    private Integer billingCycleMonths = 1; // Mensual por defecto
    
    @Column(name = "current_amount")
    private Double currentAmount; // Para manejar cambios de precio
    
    @Column(name = "amount_changed_date")
    private LocalDateTime amountChangedDate;
    
    @Column(name = "previous_subscription_id")
    private String previousSubscriptionId; // Para enlazar con versiones anteriores
    
    @PrePersist
    @Override
    public void setDefaultValues() {
        super.setDefaultValues();
        if (isActive == null) {
            isActive = true;
        }
        if (billingCycleMonths == null) {
            billingCycleMonths = 1;
        }
        if (currentAmount == null) {
            currentAmount = getAmount();
        }
        if (nextBillingDate == null) {
            nextBillingDate = getExpenseDate().plusMonths(billingCycleMonths);
        }
    }
    
    public void updateAmount(Double newAmount) {
        this.currentAmount = newAmount;
        this.amountChangedDate = LocalDateTime.now();
        // Actualizar el amount base también
        this.setAmount(newAmount);
    }
    
    public void deactivate() {
        this.isActive = false;
        this.nextBillingDate = null;
    }
    
    public void processNextBilling() {
        if (isActive && nextBillingDate != null) {
            // Actualizar próxima fecha de facturación
            nextBillingDate = nextBillingDate.plusMonths(billingCycleMonths);
        }
    }
    
    public Boolean isDue() {
        return isActive && nextBillingDate != null && 
               nextBillingDate.isBefore(LocalDateTime.now());
    }
}