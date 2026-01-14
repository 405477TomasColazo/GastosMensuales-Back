package GastosMensuales.Dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ErrorResponse {
    private String code;
    private String type;
    private String message;
    private String location;
    private String timestamp;
    
    public ErrorResponse(String code, String type, String message, String location) {
        this.code = code;
        this.type = type;
        this.message = message;
        this.location = location;
        this.timestamp = LocalDateTime.now().toString();
    }
    
    public ErrorResponse(String code, String type, String message) {
        this(code, type, message, null);
    }
}