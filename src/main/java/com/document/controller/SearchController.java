package com.document.controller;

import com.document.dto.SearchDto;
import com.document.service.CategoryService;
import com.document.service.SearchService;
import com.document.service.TagService;
import com.document.util.DocumentStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/search")
public class SearchController {

    private final SearchService searchService;
    private final CategoryService categoryService;
    private final TagService tagService;

    public SearchController(SearchService searchService, CategoryService categoryService, TagService tagService) {
        this.searchService = searchService;
        this.categoryService = categoryService;
        this.tagService = tagService;
    }

    @GetMapping
    public String search(@ModelAttribute SearchDto criteria, Model model) {
        model.addAttribute("criteria", criteria);
        model.addAttribute("results", searchService.search(criteria));
        model.addAttribute("categories", categoryService.findAllActive());
        model.addAttribute("tags", tagService.findAll());
        model.addAttribute("statuses", DocumentStatus.values());
        model.addAttribute("activeNav", "search");
        return "search/index";
    }
}
