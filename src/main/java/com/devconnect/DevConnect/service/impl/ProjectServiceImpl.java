package com.devconnect.DevConnect.service.impl;
import com.devconnect.DevConnect.dto.project.*;import com.devconnect.DevConnect.model.*;import com.devconnect.DevConnect.repository.*;import com.devconnect.DevConnect.service.ProjectService;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;import java.util.*;import java.util.stream.Collectors;
@Service @Transactional public class ProjectServiceImpl implements ProjectService {
 private final ProjectRepository repo;private final DeveloperRepository developers;
 public ProjectServiceImpl(ProjectRepository r,DeveloperRepository d){repo=r;developers=d;}
 private ProjectResponse dto(Project p){ProjectResponse x=new ProjectResponse();x.projectId=p.getProjectId();x.projectTitle=p.getProjectTitle();x.projectDescription=p.getProjectDescription();x.gitHubUrl=p.getGitHubUrl();x.projectCreatedAt=p.getProjectCreatedAt();x.skills=new ArrayList<>(p.getSkills());if(p.getProjectOwner()!=null){x.ownerId=p.getProjectOwner().getId();x.ownerName=p.getProjectOwner().getName();}return x;}
 private Developer owner(Long id){return developers.findById(id).orElseThrow(()->new IllegalArgumentException("Developer not found: "+id));}
 private void set(Project p,ProjectRequest r){p.setProjectTitle(r.projectTitle);p.setProjectDescription(r.projectDescription);p.setGitHubUrl(r.gitHubUrl);p.setProjectOwner(owner(r.ownerId));p.setSkills(r.skills==null?new ArrayList<>():new ArrayList<>(r.skills));}
 private void copy(Project p,ProjectRequest r){set(p,r);}
 public List<ProjectResponse> getAllProjects(){return repo.findAll().stream().map(this::dto).toList();}public Optional<ProjectResponse> getProjectById(Long id){return repo.findById(id).map(this::dto);}public List<ProjectResponse> getProjectBySkill(String s){return repo.findBySkill(s).stream().map(this::dto).toList();}
 public Optional<List<ProjectResponse>> getProjectByDeveloperId(Long id){if(!developers.existsById(id))return Optional.empty();return Optional.of(repo.findByDeveloperId(id).stream().map(this::dto).toList());}
 public ProjectResponse createProject(ProjectRequest r){validate(r);Project p=new Project();set(p,r);return dto(repo.save(p));}
 public Optional<ProjectResponse> replaceProject(Long id,ProjectRequest r){validate(r);return repo.findById(id).map(p->{copy(p,r);return dto(repo.save(p));});}
 // PATCH: absent fields stay unchanged; explicit null clears nullable githubUrl/skills, required title/description/ownerId reject null.
 public Optional<ProjectResponse> updateProject(Long id,Map<String,Object> u){return repo.findById(id).map(p->{if(u.containsKey("projectTitle"))p.setProjectTitle(required(u,"projectTitle"));if(u.containsKey("projectDescription"))p.setProjectDescription(required(u,"projectDescription"));if(u.containsKey("ownerId")){Object v=u.get("ownerId");if(v==null)throw new IllegalArgumentException("ownerId cannot be null");p.setProjectOwner(owner(((Number)v).longValue()));}if(u.containsKey("gitHubUrl"))p.setGitHubUrl((String)u.get("gitHubUrl"));if(u.containsKey("skills")){Object v=u.get("skills");p.setSkills(v==null?new ArrayList<>():new ArrayList<>((List<String>)v));}return dto(repo.save(p));});}
 private void validate(ProjectRequest r){if(r==null||r.projectTitle==null||r.projectDescription==null||r.ownerId==null)throw new IllegalArgumentException("projectTitle, projectDescription, and ownerId are required");}
 private String required(Map<String,Object> u,String k){if(u.get(k)==null)throw new IllegalArgumentException(k+" cannot be null");return (String)u.get(k);}
}
