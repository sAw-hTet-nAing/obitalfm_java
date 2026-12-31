package com.saw.orbitalfm.service;

import com.saw.orbitalfm.mapper.StationMapper;
import com.saw.orbitalfm.mapper.StationStreamMapper;
import com.saw.orbitalfm.model.Station;
import com.saw.orbitalfm.model.StationLanguage;
import com.saw.orbitalfm.model.StationStream;
import com.saw.orbitalfm.model.dto.request.PageRequest;
import com.saw.orbitalfm.model.dto.response.StationDetailResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import static com.saw.orbitalfm.util.QueryUtil.normalizeSearch;

@Service
@RequiredArgsConstructor
public class StationService {

    private static final double EARTH_RADIUS_KM = 6371.0;

    private final StationMapper stationMapper;
    private final StationStreamMapper stationStreamMapper;

    public List<Station> getAll(
            String search,
            String countryCode,
            Long cityExternalId,
            String genre,
            String languageCode,
            PageRequest page
    ) {
        return stationMapper.getAll(
                normalizeSearch(search),
                normalizeSearch(countryCode),
                cityExternalId,
                normalizeSearch(genre),
                normalizeSearch(languageCode),
                page
        );
    }

    public int countAll(
            String search,
            String countryCode,
            Long cityExternalId,
            String genre,
            String languageCode
    ) {
        return stationMapper.countAll(
                normalizeSearch(search),
                normalizeSearch(countryCode),
                cityExternalId,
                normalizeSearch(genre),
                normalizeSearch(languageCode)
        );
    }

    public List<Station> getLeaderboard(String countryCode, PageRequest page) {
        return stationMapper.getLeaderboard(normalizeSearch(countryCode), page);
    }

    public int countLeaderboard(String countryCode) {
        return stationMapper.countLeaderboard(normalizeSearch(countryCode));
    }

    public List<Station> getNearby(double latitude, double longitude, double radiusKm, PageRequest page) {
        BoundingBox box = computeBoundingBox(latitude, longitude, radiusKm);
        return stationMapper.getNearby(
                latitude, longitude,
                box.minLat, box.maxLat,
                box.minLon, box.maxLon,
                radiusKm, page
        );
    }

    public int countNearby(double latitude, double longitude, double radiusKm) {
        BoundingBox box = computeBoundingBox(latitude, longitude, radiusKm);
        return stationMapper.countNearby(
                latitude, longitude,
                box.minLat, box.maxLat,
                box.minLon, box.maxLon,
                radiusKm
        );
    }

    public Optional<StationDetailResponse> getDetailById(Long id) {
        Station station = stationMapper.getById(id);
        if (station == null) {
            return Optional.empty();
        }
        List<StationStream> streams = stationStreamMapper.getAllByStationId(id);
        List<StationLanguage> languages = stationMapper.getLanguagesByStationId(id);
        return Optional.of(StationDetailResponse.builder()
                .station(station)
                .streams(streams)
                .languages(languages)
                .build());
    }

    public List<StationStream> getStreamsByStationId(Long stationId, PageRequest page) {
        return stationStreamMapper.getByStationId(stationId, page);
    }

    public int countStreamsByStationId(Long stationId) {
        return stationStreamMapper.countByStationId(stationId);
    }

    private BoundingBox computeBoundingBox(double lat, double lon, double radiusKm) {
        double latDelta = Math.toDegrees(radiusKm / EARTH_RADIUS_KM);
        double cosLat = Math.max(0.0001, Math.abs(Math.cos(Math.toRadians(lat))));
        double lonDelta = Math.toDegrees(radiusKm / (EARTH_RADIUS_KM * cosLat));

        double minLat = Math.max(-90.0, lat - latDelta);
        double maxLat = Math.min(90.0, lat + latDelta);

        double minLon;
        double maxLon;
        if (lonDelta >= 180.0) {
            minLon = -180.0;
            maxLon = 180.0;
        } else {
            minLon = normalizeLongitude(lon - lonDelta);
            maxLon = normalizeLongitude(lon + lonDelta);
        }

        return new BoundingBox(minLat, maxLat, minLon, maxLon);
    }

    private double normalizeLongitude(double lon) {
        double value = ((lon + 180.0) % 360.0 + 360.0) % 360.0 - 180.0;
        return value == -180.0 && lon > 0 ? 180.0 : value;
    }

    private record BoundingBox(double minLat, double maxLat, double minLon, double maxLon) {
    }
}
