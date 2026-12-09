package com.sashia.ecommerce.shop.internal;

import com.sashia.ecommerce.identity.address.Address;
import com.sashia.ecommerce.shop.dto.ShopStatus;
import com.sashia.ecommerce.shop.member.ShopMember;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SoftDelete;
import org.hibernate.annotations.SoftDeleteType;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "shops", schema = "shop")
@SoftDelete(strategy = SoftDeleteType.TIMESTAMP, columnName = "deleted_at")
public class Shop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String phone;

    @Enumerated(EnumType.STRING)
    private ShopStatus status;

    private String description;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at", insertable = false, updatable = false)
    private LocalDateTime deletedAt;

    /* **************************** FOREIGN-KEY RELATIONS ***************************** */

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    private Address address;

    /* ******************************* TABLE RELATIONS ******************************** */

    @OneToMany(mappedBy = "shop", fetch = FetchType.LAZY)
    private Set<ShopMember> members = new LinkedHashSet<>();

}
