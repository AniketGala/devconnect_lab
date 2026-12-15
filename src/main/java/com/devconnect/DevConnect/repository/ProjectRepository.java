package com.devconnect.DevConnect.repository;
import com.devconnect.DevConnect.model.Project; import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.jpa.repository.Query; import org.springframework.data.repository.query.Param; import java.util.List;
public interface ProjectRepository extends JpaRepository<Project,Long>{
 @Query("select distinct p from Project p join p.skills s where lower(s)=lower(:skill)") List<Project> findBySkill(@Param("skill") String skill);
 @Query("select distinct p from Project p where p.projectOwner.id=:developerId or exists (select m.id from ProjectMember m where m.project=p and m.developer.id=:developerId)") List<Project> findByDeveloperId(@Param("developerId") Long developerId);
}
