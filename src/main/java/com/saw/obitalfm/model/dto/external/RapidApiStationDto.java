package com.saw.obitalfm.model.dto.external;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class RapidApiStationDto {
    private Long id;
    private String name;
    private String slug;
    private Boolean isActive;
    private String logoUrl;
    private String dialBand;
    private String dialValue;
    private String dialStripped;
    private String cleanName;
    private String alsoKnownAs;

    @JsonAlias("city_id")
    private Long cityId;

    private String cityName;
    private String countryName;
    private String countryCode;
    private String locationText;
    private String latitude;
    private String longitude;
    private String genreText;
    private Integer globalPopularity;

    private List<StreamDto> streams;
    private List<LanguageDto> languages;
    private List<CountryPopularityDto> countryPopularity;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class StreamDto {
        private Long id;
        private String streamUrl;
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

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CountryPopularityDto {
        private String countryCode;
        @JsonAlias("score")
        private Integer popularityScore;
    }
}
