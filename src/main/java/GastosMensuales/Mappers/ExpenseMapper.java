package GastosMensuales.Mappers;

import GastosMensuales.Dtos.ExpenseDto;
import GastosMensuales.Entities.Expense;
import GastosMensuales.Entities.ImmediatePaymentExpense;
import GastosMensuales.Entities.InstallmentPaymentExpense;
import GastosMensuales.Entities.SubscriptionExpense;
import GastosMensuales.Entities.ExpenseType;
import GastosMensuales.Entities.Coin;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Mapper(componentModel = "spring")
public interface ExpenseMapper {

    // Mapeo base de Expense a ExpenseDto
    @Mapping(source = "expenseDate", target = "date", qualifiedByName = "localDateTimeToString")
    @Mapping(source = "type", target = "type", qualifiedByName = "expenseTypeToString")
    @Mapping(source = "currency", target = "currency", qualifiedByName = "coinToString")
    @Mapping(target = "paymentType", expression = "java(getDiscriminatorValue(expense))")
    ExpenseDto toDto(Expense expense);

    // Mapeos específicos para cada subclase
    @Mapping(source = "expenseDate", target = "date", qualifiedByName = "localDateTimeToString")
    @Mapping(source = "type", target = "type", qualifiedByName = "expenseTypeToString")
    @Mapping(source = "currency", target = "currency", qualifiedByName = "coinToString")
    @Mapping(source = "paymentDate", target = "paymentDate", qualifiedByName = "localDateTimeToString")
    @Mapping(target = "paymentType", constant = "IMMEDIATE")
    ExpenseDto toDto(ImmediatePaymentExpense expense);

    @Mapping(source = "expenseDate", target = "date", qualifiedByName = "localDateTimeToString")
    @Mapping(source = "type", target = "type", qualifiedByName = "expenseTypeToString")
    @Mapping(source = "currency", target = "currency", qualifiedByName = "coinToString")
    @Mapping(source = "nextPaymentDate", target = "nextPaymentDate", qualifiedByName = "localDateTimeToString")
    @Mapping(source = "firstPaymentDate", target = "firstPaymentDate", qualifiedByName = "localDateTimeToString")
    @Mapping(target = "paymentType", constant = "INSTALLMENT")
    ExpenseDto toDto(InstallmentPaymentExpense expense);

    @Mapping(source = "expenseDate", target = "date", qualifiedByName = "localDateTimeToString")
    @Mapping(source = "type", target = "type", qualifiedByName = "expenseTypeToString")
    @Mapping(source = "currency", target = "currency", qualifiedByName = "coinToString")
    @Mapping(source = "nextBillingDate", target = "nextBillingDate", qualifiedByName = "localDateTimeToString")
    @Mapping(source = "amountChangedDate", target = "amountChangedDate", qualifiedByName = "localDateTimeToString")
    @Mapping(target = "paymentType", constant = "SUBSCRIPTION")
    ExpenseDto toDto(SubscriptionExpense expense);

    // Mapeo de DTO a entidades específicas
    @Mapping(source = "date", target = "expenseDate", qualifiedByName = "stringToLocalDateTime")
    @Mapping(source = "type", target = "type", qualifiedByName = "stringToExpenseType")
    @Mapping(source = "currency", target = "currency", qualifiedByName = "stringToCoin")
    @Mapping(source = "paymentDate", target = "paymentDate", qualifiedByName = "stringToLocalDateTime")
    ImmediatePaymentExpense toImmediatePaymentExpense(ExpenseDto dto);

    @Mapping(source = "date", target = "expenseDate", qualifiedByName = "stringToLocalDateTime")
    @Mapping(source = "type", target = "type", qualifiedByName = "stringToExpenseType")
    @Mapping(source = "currency", target = "currency", qualifiedByName = "stringToCoin")
    @Mapping(source = "nextPaymentDate", target = "nextPaymentDate", qualifiedByName = "stringToLocalDateTime")
    @Mapping(source = "firstPaymentDate", target = "firstPaymentDate", qualifiedByName = "stringToLocalDateTime")
    InstallmentPaymentExpense toInstallmentPaymentExpense(ExpenseDto dto);

    @Mapping(source = "date", target = "expenseDate", qualifiedByName = "stringToLocalDateTime")
    @Mapping(source = "type", target = "type", qualifiedByName = "stringToExpenseType")
    @Mapping(source = "currency", target = "currency", qualifiedByName = "stringToCoin")
    @Mapping(source = "nextBillingDate", target = "nextBillingDate", qualifiedByName = "stringToLocalDateTime")
    @Mapping(source = "amountChangedDate", target = "amountChangedDate", qualifiedByName = "stringToLocalDateTime")
    SubscriptionExpense toSubscriptionExpense(ExpenseDto dto);

    List<ExpenseDto> toDtoList(List<Expense> expenses);

    // Factory method para crear la entidad correcta basada en paymentType
    default Expense toEntity(ExpenseDto dto) {
        if (dto.getPaymentType() == null) {
            throw new IllegalArgumentException("PaymentType is required");
        }
        
        return switch (dto.getPaymentType().toUpperCase()) {
            case "IMMEDIATE" -> toImmediatePaymentExpense(dto);
            case "INSTALLMENT" -> toInstallmentPaymentExpense(dto);
            case "SUBSCRIPTION" -> toSubscriptionExpense(dto);
            default -> throw new IllegalArgumentException("Unknown payment type: " + dto.getPaymentType());
        };
    }

    // Helper method para obtener el discriminator value
    default String getDiscriminatorValue(Expense expense) {
        if (expense instanceof ImmediatePaymentExpense) {
            return "IMMEDIATE";
        } else if (expense instanceof InstallmentPaymentExpense) {
            return "INSTALLMENT";
        } else if (expense instanceof SubscriptionExpense) {
            return "SUBSCRIPTION";
        }
        return "UNKNOWN";
    }

    // Custom mapping methods for LocalDateTime
    @Named("localDateTimeToString")
    default String localDateTimeToString(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null;
    }

    @Named("stringToLocalDateTime")
    default LocalDateTime stringToLocalDateTime(String dateString) {
        return dateString != null && !dateString.isEmpty() ? LocalDateTime.parse(dateString, DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null;
    }

    // Custom mapping methods for Enums
    @Named("expenseTypeToString")
    default String expenseTypeToString(ExpenseType expenseType) {
        return expenseType != null ? expenseType.name() : null;
    }

    @Named("stringToExpenseType")
    default ExpenseType stringToExpenseType(String expenseType) {
        return expenseType != null && !expenseType.isEmpty() ? ExpenseType.valueOf(expenseType.toUpperCase()) : null;
    }

    @Named("coinToString")
    default String coinToString(Coin coin) {
        return coin != null ? coin.name() : null;
    }

    @Named("stringToCoin")
    default Coin stringToCoin(String coin) {
        return coin != null && !coin.isEmpty() ? Coin.valueOf(coin.toUpperCase()) : null;
    }
}