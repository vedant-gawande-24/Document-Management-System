package com.document.controller;

import com.document.model.Document;
import com.document.model.User;
import com.document.service.CommentService;
import com.document.service.DocumentService;
import com.document.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/comments")
public class CommentController {

    private final CommentService commentService;
    private final DocumentService documentService;
    private final UserService userService;

    public CommentController(CommentService commentService, DocumentService documentService, UserService userService) {
        this.commentService = commentService;
        this.documentService = documentService;
        this.userService = userService;
    }

    @PostMapping("/{documentId}")
    public String add(@PathVariable Long documentId,
                      @RequestParam String comment,
                      Authentication auth,
                      HttpServletRequest request,
                      RedirectAttributes redirectAttributes) {
        if (comment != null && !comment.isBlank()) {
            Document doc = documentService.getByIdOrThrow(documentId);
            User user = userService.getByEmailOrThrow(auth.getName());
            commentService.addComment(doc, user, comment, request.getRemoteAddr());
            redirectAttributes.addFlashAttribute("success", "Comment posted.");
        }
        return "redirect:/documents/" + documentId;
    }
}
