package com.document.controller;

import com.document.service.TagService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tags")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("tags", tagService.findAll());
        model.addAttribute("activeNav", "tags");
        return "tags/list";
    }

    @PostMapping("/save")
    public String save(@RequestParam String name, RedirectAttributes redirectAttributes) {
        tagService.createIfAbsent(name);
        redirectAttributes.addFlashAttribute("success", "Tag saved.");
        return "redirect:/tags";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        tagService.deleteTag(id);
        redirectAttributes.addFlashAttribute("success", "Tag deleted.");
        return "redirect:/tags";
    }
}
