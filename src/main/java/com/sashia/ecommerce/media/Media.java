package com.sashia.ecommerce.media;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
@Entity
@Table(name = "media", schema = "media")
public class Media {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String slug;

    private String storageKey;

    private String originalName;

    private String checksum;

    @Enumerated(EnumType.STRING)
    private MediaStatus status;

    @Enumerated(EnumType.STRING)
    private MediaResourceType resourceType;

    private Long resourceId;

    private Long ownerId;

    private String mimeType;

    private String extension;

    private Long size;

    private Integer displayOrder = 0;

    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> metadata;

    private String description;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

}
