package com.document.dto;

import jakarta.validation.constraints.NotBlank;

public class CommentDto {
    @NotBlank(message = "Comment cannot be empty")
    private String comment;

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
