package com.saw.obitalfm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.saw.obitalfm.model.City;
import com.saw.obitalfm.model.dto.request.PageRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CityMapper extends BaseMapper<City> {

    List<City> getAllCitiesByStateId(@Param("stateId") Long stateId, @Param("search") String search, @Param("page") PageRequest page);

    int countAllCitiesByStateId(@Param("stateId") Long stateId, @Param("search") String search);

    int refreshRadioCounts();

    int upsert(@Param("city") City city);
}
