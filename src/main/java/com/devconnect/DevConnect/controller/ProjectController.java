package com.devconnect.DevConnect.controller;
import com.devconnect.DevConnect.dto.project.*;import com.devconnect.DevConnect.service.ProjectService;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import java.util.*;
@RestController @RequestMapping("/api/v1/projects") public class ProjectController {
 private final ProjectService service;public ProjectController(ProjectService s){service=s;}
 @GetMapping public List<ProjectResponse> all(){return service.getAllProjects();}
 @GetMapping("/{projectId}") public ResponseEntity<ProjectResponse> one(@PathVariable Long projectId){return service.getProjectById(projectId).map(ResponseEntity::ok).orElseGet(()->ResponseEntity.notFound().build());}
 @GetMapping("/search") public List<ProjectResponse> search(@RequestParam String skill){return service.getProjectBySkill(skill);}
 @GetMapping("/developer/{developerId}") public ResponseEntity<List<ProjectResponse>> byDeveloper(@PathVariable Long developerId){return service.getProjectByDeveloperId(developerId).map(ResponseEntity::ok).orElseGet(()->ResponseEntity.notFound().build());}
 @PostMapping public ResponseEntity<?> create(@RequestBody ProjectRequest r){try{return ResponseEntity.status(HttpStatus.CREATED).body(service.createProject(r));}catch(IllegalArgumentException e){return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()));}}
 @PutMapping("/{projectId}") public ResponseEntity<?> put(@PathVariable Long projectId,@RequestBody ProjectRequest r){try{return service.replaceProject(projectId,r).<ResponseEntity<?>>map(ResponseEntity::ok).orElseGet(()->ResponseEntity.notFound().build());}catch(IllegalArgumentException e){return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()));}}
 @PatchMapping("/{projectId}") public ResponseEntity<?> patch(@PathVariable Long projectId,@RequestBody Map<String,Object> r){try{return service.updateProject(projectId,r).<ResponseEntity<?>>map(ResponseEntity::ok).orElseGet(()->ResponseEntity.notFound().build());}catch(IllegalArgumentException e){return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()));}}
}
