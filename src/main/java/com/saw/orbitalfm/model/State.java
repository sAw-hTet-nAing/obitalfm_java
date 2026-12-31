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
@TableName("states")
public class State {
    @TableId
    private Long id;

    private Long externalId;
    private Long countryId;

    private String fullName;
    private String shortName;

    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    private String countryName;
    private Long radioCount;

    private OffsetDateTime sourceCreatedAt;
    private OffsetDateTime sourceUpdatedAt;
}
