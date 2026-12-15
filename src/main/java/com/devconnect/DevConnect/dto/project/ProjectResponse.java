package com.devconnect.DevConnect.dto.project;
import java.time.LocalDateTime; import java.util.List;
public class ProjectResponse { public Long projectId,ownerId; public String projectTitle,projectDescription,gitHubUrl,ownerName; public LocalDateTime projectCreatedAt; public List<String> skills; public ProjectResponse(){} }
