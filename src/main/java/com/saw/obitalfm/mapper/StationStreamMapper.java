package com.saw.obitalfm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.saw.obitalfm.model.StationStream;
import com.saw.obitalfm.model.dto.request.PageRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface StationStreamMapper extends BaseMapper<StationStream> {

    List<StationStream> getByStationId(
            @Param("stationId") Long stationId,
            @Param("page") PageRequest page
    );

    int countByStationId(@Param("stationId") Long stationId);

    List<StationStream> getAllByStationId(@Param("stationId") Long stationId);

    int upsert(@Param("stream") StationStream stream);
}
