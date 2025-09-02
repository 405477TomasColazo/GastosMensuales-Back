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
    private String paymentMethod;
    private String date;
    private String type;
    private String currency;
    private Integer installments;
}
