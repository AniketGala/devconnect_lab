package com.devconnect.DevConnect.dto.developer;
import java.time.LocalDateTime; import java.util.List;
public class DeveloperResponse {
 public Long id; public String name,email,phoneNumber,bio,city,linkedInURL,githubInURL; public Double yearsOfExperience; public LocalDateTime createdAt,updatedAt; public List<String> skills;
 public DeveloperResponse(){}
}
