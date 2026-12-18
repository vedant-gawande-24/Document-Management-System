package com.document.dto;

import com.document.util.PermissionLevel;

public class PermissionDto {
    private Long documentId;
    private Long userId;
    private PermissionLevel permissionLevel = PermissionLevel.READ;

    public Long getDocumentId() { return documentId; }
    public void setDocumentId(Long documentId) { this.documentId = documentId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public PermissionLevel getPermissionLevel() { return permissionLevel; }
    public void setPermissionLevel(PermissionLevel permissionLevel) { this.permissionLevel = permissionLevel; }
}
