package com.example.buildsite.config;

import com.example.buildsite.model.SiteSetting;
import com.example.buildsite.repo.SiteSettingRepository;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Makes the editable site settings available as ${site} in every template. */
@ControllerAdvice
public class GlobalModel {
    private final SiteSettingRepository settings;
    public GlobalModel(SiteSettingRepository settings) { this.settings = settings; }

    @ModelAttribute("site")
    public SiteSetting site() { return settings.findById(1L).orElseGet(SiteSetting::new); }
}
