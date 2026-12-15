package com.devconnect.DevConnect.repository;
import com.devconnect.DevConnect.model.Developer; import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.jpa.repository.Query; import org.springframework.data.repository.query.Param; import java.util.*;
public interface DeveloperRepository extends JpaRepository<Developer,Long>{
 Optional<Developer> findByEmail(String email); Optional<Developer> findByPhoneNumber(String phoneNumber);
 @Query("select d from Developer d where lower(d.email)=lower(:email) or d.phoneNumber=:phone") Optional<Developer> findByEmailOrPhone(@Param("email") String email,@Param("phone") String phone);
 @Query("select distinct d from Developer d join d.skills s where lower(s.name)=lower(:skill)") List<Developer> findBySkill(@Param("skill") String skill);
}
