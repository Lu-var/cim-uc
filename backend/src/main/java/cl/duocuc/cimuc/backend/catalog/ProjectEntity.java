package cl.duocuc.cimuc.backend.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "project_catalog")
public class ProjectEntity {

    @Id
    private Long id;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(name = "project_year", nullable = false)
    private Integer year;

    @Column(nullable = false, length = 40)
    private String status;

    @Column(nullable = false)
    private Integer areaId;

    @Column(nullable = false, length = 120)
    private String areaName;

    protected ProjectEntity() {}

    public ProjectEntity(Long id, String title, String description, Integer year, String status,
                         Integer areaId, String areaName) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.year = year;
        this.status = status;
        this.areaId = areaId;
        this.areaName = areaName;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Integer getYear() { return year; }
    public String getStatus() { return status; }
    public Integer getAreaId() { return areaId; }
    public String getAreaName() { return areaName; }
}
