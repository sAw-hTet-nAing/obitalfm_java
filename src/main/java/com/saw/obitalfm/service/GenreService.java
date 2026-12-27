package com.saw.obitalfm.service;

import com.saw.obitalfm.mapper.GenreMapper;
import com.saw.obitalfm.model.Genre;
import com.saw.obitalfm.model.dto.request.PageRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.saw.obitalfm.util.QueryUtil.normalizeSearch;

@Service
@RequiredArgsConstructor
public class GenreService {

    private final GenreMapper genreMapper;

    public List<Genre> getAll(String search, PageRequest page) {
        return genreMapper.getAll(normalizeSearch(search), page);
    }

    public int countAll(String search) {
        return genreMapper.countAll(normalizeSearch(search));
    }
}
