package GastosMensuales.Dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ExpenseDto {
    private String id;
    private String description;
    private Double amount;
    private String date;
    private String type;
    private String currency;
    private String paymentType; // "IMMEDIATE", "INSTALLMENT", "SUBSCRIPTION"
    
    // Campos específicos de ImmediatePaymentExpense
    private String paymentDate;
    private Boolean isFundsDeducted;
    private String paymentSource;
    
    // Campos específicos de InstallmentPaymentExpense
    private Integer totalInstallments;
    private Integer installmentsPaid;
    private Double installmentAmount;
    private String nextPaymentDate;
    private String firstPaymentDate;
    private Boolean isFullyPaid;
    
    // Campos específicos de SubscriptionExpense
    private String subscriptionName;
    private Boolean isActive;
    private String nextBillingDate;
    private Integer billingCycleMonths;
    private Double currentAmount;
    private String amountChangedDate;
    private String previousSubscriptionId;
}
