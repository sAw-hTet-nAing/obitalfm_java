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
@TableName("station_streams")
public class StationStream {

    @TableId
    private Long id;

    private Long stationId;
    private Long externalStreamId;
    private String streamUrl;
    private Boolean isHttps;
    private String protocol;
    private String codec;
    private Integer bitrate;
    private String contentType;
    private Boolean works;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
