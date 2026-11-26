package com.sashia.ecommerce.catalog.tag;

import com.sashia.ecommerce.catalog.item.Item;
import com.sashia.ecommerce.catalog.item.dto.ItemType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "tags", schema = "catalog")
public class Tag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private ItemType itemType;

    private String name;

    @CreationTimestamp
    private LocalDateTime createdAt;

    /* ******************************* TABLE RELATIONS ******************************** */

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "tags")
    private Set<Item> items = new LinkedHashSet<>();

}
