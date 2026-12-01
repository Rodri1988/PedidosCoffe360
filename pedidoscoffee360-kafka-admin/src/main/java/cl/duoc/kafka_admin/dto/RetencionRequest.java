package cl.duoc.kafka_admin.dto;
import jakarta.validation.constraints.*;
public record RetencionRequest(
    @NotNull
    @Min(60000)
    Long retentionMs
) {
    
}
