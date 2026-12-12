package org.example.websitetechworld.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;

@Getter
@Setter
@Entity
@Table(name = "banner")
public class Banner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_banner", nullable = false)
    private Integer id;

    @Size(max = 500)
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Size(max = 200)
    @Nationalized
    @Column(name = "title", length = 200)
    private String title;

    @Size(max = 300)
    @Nationalized
    @Column(name = "subtitle", length = 300)
    private String subtitle;

    @Size(max = 100)
    @Nationalized
    @Column(name = "badge", length = 100)
    private String badge;

    @Size(max = 300)
    @Column(name = "link_url", length = 300)
    private String linkUrl;

    @Column(name = "display_order")
    private Integer displayOrder = 1;

    @Column(name = "active")
    private Boolean active = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "banner_type", length = 20)
    private BannerType bannerType = BannerType.MAIN;

    public enum BannerType {
        MAIN, SUB
    }
}
