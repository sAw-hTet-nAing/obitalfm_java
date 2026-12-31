package com.saw.orbitalfm.model.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.saw.orbitalfm.model.type.OrderDir;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageRequest {
    @JsonSetter(nulls = Nulls.SKIP)
    @Min(1)
    @Max(100)
    @Schema(description = "Number of items per page", example = "20", minimum = "1", maximum = "100")
    private int size = 100;
    @JsonSetter(nulls = Nulls.SKIP)
    @Min(1)
    @Schema(description = "Page number", example = "1", minimum = "1")
    private int page = 1;
    @JsonSetter(nulls = Nulls.SKIP)
    @Schema(description = "Field to order by", example = "id")
    private String orderBy = "id";
    @JsonSetter(nulls = Nulls.SKIP)
    @Schema(description = "Order direction", example = "ASC")
    private OrderDir orderDir = OrderDir.ASC;


    @JsonIgnore
    public int getOffset() {
        return (page - 1) * size;
    }
}
