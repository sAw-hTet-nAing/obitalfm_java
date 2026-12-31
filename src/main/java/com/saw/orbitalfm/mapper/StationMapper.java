package com.saw.orbitalfm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.saw.orbitalfm.model.Station;
import com.saw.orbitalfm.model.StationLanguage;
import com.saw.orbitalfm.model.dto.request.PageRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface StationMapper extends BaseMapper<Station> {

    List<Station> getAll(
            @Param("search") String search,
            @Param("countryCode") String countryCode,
            @Param("cityExternalId") Long cityExternalId,
            @Param("genre") String genre,
            @Param("languageCode") String languageCode,
            @Param("page") PageRequest page
    );

    int countAll(
            @Param("search") String search,
            @Param("countryCode") String countryCode,
            @Param("cityExternalId") Long cityExternalId,
            @Param("genre") String genre,
            @Param("languageCode") String languageCode
    );

    List<Station> getLeaderboard(
            @Param("countryCode") String countryCode,
            @Param("page") PageRequest page
    );

    int countLeaderboard(@Param("countryCode") String countryCode);

    List<Station> getNearby(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("minLat") double minLat,
            @Param("maxLat") double maxLat,
            @Param("minLon") double minLon,
            @Param("maxLon") double maxLon,
            @Param("radiusKm") double radiusKm,
            @Param("page") PageRequest page
    );

    int countNearby(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("minLat") double minLat,
            @Param("maxLat") double maxLat,
            @Param("minLon") double minLon,
            @Param("maxLon") double maxLon,
            @Param("radiusKm") double radiusKm
    );

    Station getById(@Param("id") Long id);

    List<StationLanguage> getLanguagesByStationId(@Param("stationId") Long stationId);

    int upsert(@Param("station") Station station);

    int upsertLanguage(@Param("lang") StationLanguage lang);

    int upsertCountryPopularity(@Param("popularity") com.saw.orbitalfm.model.StationCountryPopularity popularity);
}
