package com.saw.orbitalfm.model.dto.external;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class RapidApiStationDto {
    private Long id;
    private String name;
    private String slug;
    private Boolean isActive;

    @JsonAlias("logoUrl")
    private String logo;

    private DialDto dial;
    private AliasesDto aliases;
    private LocationDto location;
    private GenreDto genre;
    private PopularityDto popularity;

    private List<StreamDto> streams;
    private List<LanguageDto> languages;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DialDto {
        private String band;
        private String dial;
        private String dialStripped;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AliasesDto {
        private String cleanName;
        private String alsoKnownAs;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class LocationDto {
        @JsonAlias("city_id")
        private Long cityId;
        private String cityName;
        private String countryName;
        private String countryCode;
        private String locationText;
        private CoordinatesDto coordinates;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CoordinatesDto {
        private String latitude;
        private String longitude;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GenreDto {
        private String text;
        private List<String> tags;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PopularityDto {
        private Integer global;
        private Map<String, Integer> byCountry;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class StreamDto {
        private Long id;
        @JsonAlias("streamUrl")
        private String url;
        private Boolean isHttps;
        private String protocol;
        private String codec;
        private Integer bitrate;
        private String contentType;
        private Boolean works;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class LanguageDto {
        @JsonAlias("languageCode")
        private String code;
        @JsonAlias("languageName")
        private String name;
    }
}
