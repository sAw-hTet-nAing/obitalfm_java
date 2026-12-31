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
@TableName("stations")
public class Station {

    @TableId
    private Long id;

    private Long externalId;
    private String name;
    private String slug;
    private Boolean isActive;
    private String logoUrl;
    private String dialBand;
    private String dialValue;
    private String dialStripped;
    private String cleanName;
    private String alsoKnownAs;
    private Long cityExternalId;
    private String cityName;
    private String countryName;
    private String countryCode;
    private String locationText;
    private Double latitude;
    private Double longitude;
    private String genreText;
    private Integer globalPopularity;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
