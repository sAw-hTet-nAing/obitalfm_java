package com.saw.orbitalfm.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("cities")
public class City {
    @TableId
    private Long id;
    private Long externalId;
    private Long stateId;

    private String name;
    private Double latitude;
    private Double longitude;

    private String stateName;
    private String countryName;
    private Long radioCount;
    private OffsetDateTime sourceCreatedAt;
    private OffsetDateTime sourceUpdatedAt;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;


}
