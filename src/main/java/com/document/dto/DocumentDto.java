package com.document.dto;

import com.document.util.DocumentStatus;
import jakarta.validation.constraints.NotBlank;

public class DocumentDto {
    @NotBlank(message = "Title is required")
    private String title;
    private String description;
    private Long categoryId;
    private DocumentStatus status = DocumentStatus.DRAFT;
    private String tags;
    private String changeNotes;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public DocumentStatus getStatus() { return status; }
    public void setStatus(DocumentStatus status) { this.status = status; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    public String getChangeNotes() { return changeNotes; }
    public void setChangeNotes(String changeNotes) { this.changeNotes = changeNotes; }
}
