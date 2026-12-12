package com.saw.obitalfm.model.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.saw.obitalfm.model.type.OrderDir;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageRequest {
    @JsonSetter(nulls = Nulls.SKIP)
    private int size = 200;
    @JsonSetter(nulls = Nulls.SKIP)
    private int page = 1;
    @JsonSetter(nulls = Nulls.SKIP)
    private String orderBy = "id";
    @JsonSetter(nulls = Nulls.SKIP)
    private OrderDir orderDir = OrderDir.ASC;

    @JsonIgnore
    public int getOffset() {
        return (page - 1) * size;
    }
}
