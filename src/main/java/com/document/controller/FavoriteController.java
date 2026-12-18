package com.document.controller;

import com.document.model.Document;
import com.document.model.User;
import com.document.service.DocumentService;
import com.document.service.FavoriteService;
import com.document.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;
    private final DocumentService documentService;
    private final UserService userService;

    public FavoriteController(FavoriteService favoriteService, DocumentService documentService, UserService userService) {
        this.favoriteService = favoriteService;
        this.documentService = documentService;
        this.userService = userService;
    }

    @GetMapping
    public String list(Authentication auth, Model model) {
        User user = userService.getByEmailOrThrow(auth.getName());
        model.addAttribute("favorites", favoriteService.findByUser(user.getId()));
        model.addAttribute("activeNav", "favorites");
        return "favorites/list";
    }

    @PostMapping("/toggle/{documentId}")
    public String toggle(@PathVariable Long documentId,
                         Authentication auth,
                         HttpServletRequest request,
                         RedirectAttributes redirectAttributes) {
        User user = userService.getByEmailOrThrow(auth.getName());
        Document doc = documentService.getByIdOrThrow(documentId);
        boolean added = favoriteService.toggle(user, doc, request.getRemoteAddr());
        redirectAttributes.addFlashAttribute("success", added ? "Added to favorites." : "Removed from favorites.");
        return "redirect:/documents/" + documentId;
    }
}
