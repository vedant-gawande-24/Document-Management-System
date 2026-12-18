package com.document.model;

import jakarta.persistence.*;

@Entity
@Table(name = "document_tag_mapping",
       uniqueConstraints = @UniqueConstraint(columnNames = {"document_id", "tag_id"}))
public class DocumentTagMapping {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tag_id", nullable = false)
    private DocumentTag tag;

    public DocumentTagMapping() {}

    public DocumentTagMapping(Document document, DocumentTag tag) {
        this.document = document;
        this.tag = tag;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Document getDocument() { return document; }
    public void setDocument(Document document) { this.document = document; }
    public DocumentTag getTag() { return tag; }
    public void setTag(DocumentTag tag) { this.tag = tag; }
}
