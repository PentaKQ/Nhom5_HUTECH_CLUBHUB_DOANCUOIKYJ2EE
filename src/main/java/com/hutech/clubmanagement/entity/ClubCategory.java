package com.hutech.clubmanagement.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "club_categories")
public class ClubCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 255)
    private String description;

    @Column(name = "icon_class", length = 60)
    private String iconClass;

    public ClubCategory() {
    }

    public ClubCategory(String name, String description, String iconClass) {
        this.name = name;
        this.description = description;
        this.iconClass = iconClass;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIconClass() {
        return iconClass;
    }

    public void setIconClass(String iconClass) {
        this.iconClass = iconClass;
    }
}
