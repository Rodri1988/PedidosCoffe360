package cl.duoc.kafka_admin.dto;
import jakarta.validation.constraints.*;
public record ParticionesRequest(
    @NotNull
    @Min(1)
    @Max(12)
    Integer total
) {
    
}
