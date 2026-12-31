package com.saw.orbitalfm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.saw.orbitalfm.model.City;
import com.saw.orbitalfm.model.dto.request.PageRequest;
import com.saw.orbitalfm.model.dto.response.CityBeaconResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CityMapper extends BaseMapper<City> {

    List<City> getAllCitiesByStateId(@Param("stateId") Long stateId, @Param("search") String search, @Param("page") PageRequest page);

    int countAllCitiesByStateId(@Param("stateId") Long stateId, @Param("search") String search);

    int refreshRadioCounts();

    int upsert(@Param("city") City city);

    List<CityBeaconResponse> getGlobeCities(@Param("minLat") Double minLat, @Param("maxLat") Double maxLat, @Param("minLon") Double minLon, @Param("maxLon") Double maxLon, @Param("limit") Integer limit);

    List<CityBeaconResponse> getPopularCities(@Param("limit") Integer limit);
}
