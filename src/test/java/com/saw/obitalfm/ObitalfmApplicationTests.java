package com.saw.obitalfm;

import com.saw.obitalfm.mapper.CountryMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ObitalfmApplicationTests {

    @Autowired(required = false)
    private CountryMapper countryMapper;

    @Test
    void contextLoads() {
        Assertions.assertNotNull(countryMapper, "CountryMapper should be injected by MyBatis-Plus");
    }

}
