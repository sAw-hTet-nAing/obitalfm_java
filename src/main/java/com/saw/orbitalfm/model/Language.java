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
@NoArgsConstructor
@AllArgsConstructor
@TableName("languages")
public class Language {

    @TableId
    private Long id;

    private Long externalId;
    private String name;
    private String code;
    private Long radioCount;
    private OffsetDateTime sourceCreatedAt;
    private OffsetDateTime sourceUpdatedAt;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
