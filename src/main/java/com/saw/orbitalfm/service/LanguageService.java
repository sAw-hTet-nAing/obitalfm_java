package com.saw.orbitalfm.service;

import com.saw.orbitalfm.mapper.LanguageMapper;
import com.saw.orbitalfm.model.Language;
import com.saw.orbitalfm.model.dto.request.PageRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.saw.orbitalfm.util.QueryUtil.normalizeSearch;

@Service
@RequiredArgsConstructor
public class LanguageService {

    private final LanguageMapper languageMapper;

    public List<Language> getAll(String search, PageRequest page) {
        return languageMapper.getAll(normalizeSearch(search), page);
    }

    public int countAll(String search) {
        return languageMapper.countAll(normalizeSearch(search));
    }
}
