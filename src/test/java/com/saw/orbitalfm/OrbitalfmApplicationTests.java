package com.saw.orbitalfm;

import com.saw.orbitalfm.mapper.CountryMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class OrbitalfmApplicationTests {

    @Autowired(required = false)
    private CountryMapper countryMapper;

    @Test
    void contextLoads() {
        Assertions.assertNotNull(countryMapper, "CountryMapper should be injected by MyBatis-Plus");
    }

}
