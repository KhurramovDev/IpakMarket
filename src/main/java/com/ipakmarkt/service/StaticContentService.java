package com.ipakmarkt.service;

import com.ipakmarkt.entity.CompanySetting;
import com.ipakmarkt.entity.StaticPage;

import java.util.List;

public interface StaticContentService {
    StaticPage getPage(String slug);
    List<CompanySetting> getFooterSettings();
}
