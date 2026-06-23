package com.ipakmarkt.controller;

import com.ipakmarkt.entity.CompanySetting;
import com.ipakmarkt.entity.StaticPage;
import com.ipakmarkt.service.StaticContentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping
public class StaticContentController {

    private final StaticContentService staticContentService;

    public StaticContentController(StaticContentService staticContentService) {
        this.staticContentService = staticContentService;
    }

    @GetMapping("/pages/{slug}")
    public ResponseEntity<StaticPage> getPage(@PathVariable String slug) {
        return ResponseEntity.ok(staticContentService.getPage(slug));
    }

    @GetMapping("/settings/footer")
    public ResponseEntity<List<CompanySetting>> getFooterSettings() {
        return ResponseEntity.ok(staticContentService.getFooterSettings());
    }
}
