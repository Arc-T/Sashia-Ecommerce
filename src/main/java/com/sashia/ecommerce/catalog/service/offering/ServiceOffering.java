package com.sashia.ecommerce.catalog.service.offering;

import com.sashia.ecommerce.catalog.item.Item;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "service_offerings", schema = "catalog")
public class ServiceOffering {

    @Id
    private Long id;

    @MapsId
    @OneToOne
    @JoinColumn(name = "id")
    private Item item;

    private String name;

    private String description;

}
