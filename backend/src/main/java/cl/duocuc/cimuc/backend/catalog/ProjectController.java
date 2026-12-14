package cl.duocuc.cimuc.backend.catalog;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectRepository projects;

    public ProjectController(ProjectRepository projects) {
        this.projects = projects;
    }

    @GetMapping
    public List<ProjectResponse> list(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Integer areaId,
            @RequestParam(required = false) Integer year
    ) {
        return projects.findAll().stream()
                .filter(project -> query == null || query.isBlank()
                        || (project.getTitle() + " " + project.getDescription())
                        .toLowerCase().contains(query.trim().toLowerCase()))
                .filter(project -> areaId == null || project.getAreaId().equals(areaId))
                .filter(project -> year == null || project.getYear().equals(year))
                .map(ProjectResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public ProjectResponse get(@PathVariable Long id) {
        return projects.findById(id).map(ProjectResponse::from)
                .orElseThrow(() -> new NoSuchElementException("No se encontró el proyecto."));
    }

    public record ProjectResponse(
            Long id, String title, String description, Integer year,
            String status, Integer areaId, String areaName
    ) {
        static ProjectResponse from(ProjectEntity project) {
            return new ProjectResponse(project.getId(), project.getTitle(), project.getDescription(),
                    project.getYear(), project.getStatus(), project.getAreaId(), project.getAreaName());
        }
    }
}
