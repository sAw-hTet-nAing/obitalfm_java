package com.saw.obitalfm.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.saw.obitalfm.model.State;
import com.saw.obitalfm.model.dto.request.PageRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface StateMapper extends BaseMapper<State> {

    List<State> getAllStatesByCountryId(@Param("countryId") Long countryId, @Param("search") String search, @Param("page") PageRequest page);

    int countAllStatesByCountryId(@Param("countryId") Long countryId, @Param("search") String search);


    int upsert(@Param("state") State state);

}