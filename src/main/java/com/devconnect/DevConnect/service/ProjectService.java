package com.devconnect.DevConnect.service;
import com.devconnect.DevConnect.dto.project.*; import java.util.*;
public interface ProjectService { List<ProjectResponse> getAllProjects(); Optional<ProjectResponse> getProjectById(Long id); List<ProjectResponse> getProjectBySkill(String skill); Optional<List<ProjectResponse>> getProjectByDeveloperId(Long developerId); ProjectResponse createProject(ProjectRequest request); Optional<ProjectResponse> replaceProject(Long id,ProjectRequest request); Optional<ProjectResponse> updateProject(Long id,Map<String,Object> updates); }
