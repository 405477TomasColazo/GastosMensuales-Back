package GastosMensuales.Mappers;

import GastosMensuales.Dtos.ExpenseDto;
import GastosMensuales.Entities.Expense;
import GastosMensuales.Entities.ExpenseType;
import GastosMensuales.Entities.PaymentMethod;
import GastosMensuales.Entities.Coin;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Mapper(componentModel = "spring")
public interface ExpenseMapper {

    @Mapping(source = "expenseDate", target = "date", qualifiedByName = "localDateTimeToString")
    @Mapping(source = "type", target = "type", qualifiedByName = "expenseTypeToString")
    @Mapping(source = "paymentMethod", target = "paymentMethod", qualifiedByName = "paymentMethodToString")
    @Mapping(source = "currency", target = "currency", qualifiedByName = "coinToString")
    ExpenseDto toDto(Expense expense);

    @Mapping(source = "date", target = "expenseDate", qualifiedByName = "stringToLocalDateTime")
    @Mapping(source = "type", target = "type", qualifiedByName = "stringToExpenseType")
    @Mapping(source = "paymentMethod", target = "paymentMethod", qualifiedByName = "stringToPaymentMethod")
    @Mapping(source = "currency", target = "currency", qualifiedByName = "stringToCoin")
    Expense toEntity(ExpenseDto dto);

    List<ExpenseDto> toDtoList(List<Expense> expenses);
    List<Expense> toEntityList(List<ExpenseDto> dtos);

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

    @Named("paymentMethodToString")
    default String paymentMethodToString(PaymentMethod paymentMethod) {
        return paymentMethod != null ? paymentMethod.name() : null;
    }

    @Named("stringToPaymentMethod")
    default PaymentMethod stringToPaymentMethod(String paymentMethod) {
        return paymentMethod != null && !paymentMethod.isEmpty() ? PaymentMethod.valueOf(paymentMethod.toUpperCase()) : null;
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