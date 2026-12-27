package com.saw.obitalfm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.saw.obitalfm.model.Country;
import com.saw.obitalfm.model.dto.request.PageRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CountryMapper extends BaseMapper<Country> {

    List<Country> getAll(@Param("search") String search, @Param("page") PageRequest page);

    int countAll(@Param("search") String search);

    int upsert(@Param("country") Country country);
}
