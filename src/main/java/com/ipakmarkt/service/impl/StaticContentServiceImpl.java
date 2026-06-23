package com.ipakmarkt.service.impl;

import com.ipakmarkt.entity.CompanySetting;
import com.ipakmarkt.entity.StaticPage;
import com.ipakmarkt.repository.CompanySettingRepository;
import com.ipakmarkt.repository.StaticPageRepository;
import com.ipakmarkt.service.StaticContentService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StaticContentServiceImpl implements StaticContentService {

    private final StaticPageRepository staticPageRepository;
    private final CompanySettingRepository companySettingRepository;

    public StaticContentServiceImpl(StaticPageRepository staticPageRepository,
                                    CompanySettingRepository companySettingRepository) {
        this.staticPageRepository = staticPageRepository;
        this.companySettingRepository = companySettingRepository;
    }

    @Override
    public StaticPage getPage(String slug) {
        return staticPageRepository.findBySlug(slug)
                .orElseThrow(() -> new IllegalArgumentException("Page not found: " + slug));
    }

    @Override
    @Cacheable(value = "footerSettings")
    public List<CompanySetting> getFooterSettings() {
        return companySettingRepository.findAll();
    }
}
