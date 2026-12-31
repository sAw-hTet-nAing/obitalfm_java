package com.saw.orbitalfm.service;

import com.saw.orbitalfm.mapper.GenreMapper;
import com.saw.orbitalfm.model.Genre;
import com.saw.orbitalfm.model.dto.request.PageRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.saw.orbitalfm.util.QueryUtil.normalizeSearch;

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
