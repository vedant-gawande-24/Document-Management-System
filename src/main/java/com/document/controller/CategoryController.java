package com.document.controller;

import com.document.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("categories", categoryService.findAllActive());
        model.addAttribute("activeNav", "categories");
        return "categories/list";
    }

    @PostMapping("/save")
    public String save(@RequestParam String name,
                       @RequestParam(required = false) String description,
                       @RequestParam(required = false) Long parentId,
                       RedirectAttributes redirectAttributes) {
        categoryService.save(name, description, parentId);
        redirectAttributes.addFlashAttribute("success", "Category saved.");
        return "redirect:/categories";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        categoryService.softDelete(id);
        redirectAttributes.addFlashAttribute("success", "Category archived.");
        return "redirect:/categories";
    }
}
