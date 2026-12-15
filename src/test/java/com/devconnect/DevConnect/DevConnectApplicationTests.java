package com.devconnect.DevConnect;

import org.junit.jupiter.api.Test;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.annotation.DirtiesContext;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:devconnect;DB_CLOSE_DELAY=-1;MODE=PostgreSQL","spring.datasource.driver-class-name=org.h2.Driver","spring.datasource.username=sa","spring.datasource.password=","spring.jpa.hibernate.ddl-auto=create-drop","spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"})
@AutoConfigureMockMvc
@DirtiesContext(classMode=DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class DevConnectApplicationTests {
 @Autowired MockMvc mvc;
 @Autowired EntityManager entityManager;
 @Autowired PlatformTransactionManager transactionManager;
 private String developer() throws Exception {
  String body="{\"name\":\"Ada Dev\",\"email\":\"ada@example.com\",\"phoneNumber\":\"+1-123456789\",\"bio\":\"Engineer\",\"city\":\"London\",\"yearsOfExperience\":5,\"skills\":[\"Java\"]}";
  mvc.perform(post("/api/v1/developers").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated()).andExpect(jsonPath("$.id").isNumber()).andExpect(jsonPath("$.createdAt").exists()).andExpect(jsonPath("$.skills[0]").value("Java")); return body;
 }
 @Test void developerCrudSearchPatchAndConflict() throws Exception {
  developer(); mvc.perform(get("/api/v1/developers")).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").isNumber());
  mvc.perform(get("/api/v1/developers/1")).andExpect(status().isOk()).andExpect(jsonPath("$.email").value("ada@example.com"));
  mvc.perform(get("/api/v1/developers/search").param("skill","java")).andExpect(status().isOk()).andExpect(jsonPath("$[0].name").value("Ada Dev"));
  mvc.perform(patch("/api/v1/developers/1").contentType(MediaType.APPLICATION_JSON).content("{\"city\":\"Paris\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Ada Dev")).andExpect(jsonPath("$.city").value("Paris"));
  mvc.perform(put("/api/v1/developers/1").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Ada Lovelace\",\"email\":\"ada@example.com\",\"phoneNumber\":\"+1-123456789\",\"bio\":\"Mathematician\",\"city\":\"London\",\"yearsOfExperience\":6,\"skills\":[]}")).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Ada Lovelace"));
  mvc.perform(patch("/api/v1/developers/1").contentType(MediaType.APPLICATION_JSON).content("{\"city\":null,\"skills\":null}")).andExpect(status().isOk()).andExpect(jsonPath("$.city").doesNotExist()).andExpect(jsonPath("$.skills").isEmpty()).andExpect(jsonPath("$.name").value("Ada Lovelace"));
  mvc.perform(patch("/api/v1/developers/1").contentType(MediaType.APPLICATION_JSON).content("{\"email\":null}")).andExpect(status().isBadRequest());
  mvc.perform(post("/api/v1/developers").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Duplicate\",\"email\":\"ada@example.com\",\"phoneNumber\":\"+1-999999999\",\"bio\":\"x\"}")).andExpect(status().isConflict());
  mvc.perform(get("/api/v1/developers/999")).andExpect(status().isNotFound());
  mvc.perform(get("/api/v1/developers/search").param("skill","Rust")).andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
 }
 @Test void projectCrudSearchAndDeveloperLookup() throws Exception {
  mvc.perform(post("/api/v1/developers").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Grace Dev\",\"email\":\"grace@example.com\",\"phoneNumber\":\"+1-111111111\",\"bio\":\"Builder\"}")).andExpect(status().isCreated());
  String body="{\"projectTitle\":\"Compiler\",\"projectDescription\":\"A compiler\",\"ownerId\":1,\"gitHubUrl\":\"https://example.com/repo\",\"skills\":[\"Java\"]}";
  mvc.perform(post("/api/v1/projects").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated()).andExpect(jsonPath("$.ownerId").value(1)).andExpect(jsonPath("$.projectCreatedAt").exists());
  mvc.perform(get("/api/v1/projects")).andExpect(status().isOk()).andExpect(jsonPath("$[0].projectTitle").value("Compiler"));
  mvc.perform(get("/api/v1/projects/1")).andExpect(status().isOk()).andExpect(jsonPath("$.ownerId").value(1));
  mvc.perform(get("/api/v1/projects/search").param("skill","java")).andExpect(status().isOk()).andExpect(jsonPath("$[0].projectId").isNumber());
  mvc.perform(get("/api/v1/projects/developer/1")).andExpect(status().isOk()).andExpect(jsonPath("$[0].ownerId").value(1));
  mvc.perform(post("/api/v1/developers").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Member Dev\",\"email\":\"member@example.com\",\"phoneNumber\":\"+1-222222222\",\"bio\":\"Contributor\"}")).andExpect(status().isCreated());
  new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
   Developer member=entityManager.find(Developer.class,2L); Project project=entityManager.find(Project.class,1L);
   ProjectMember link=new ProjectMember(); link.setDeveloper(member); link.setProject(project); link.setRole(ProjectMemberRole.MEMBER); entityManager.persist(link);
  });
  mvc.perform(get("/api/v1/projects/developer/2")).andExpect(status().isOk()).andExpect(jsonPath("$[0].projectTitle").value("Compiler"));
  mvc.perform(patch("/api/v1/projects/1").contentType(MediaType.APPLICATION_JSON).content("{\"projectTitle\":\"Compiler 2\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.projectDescription").value("A compiler"));
  mvc.perform(patch("/api/v1/projects/1").contentType(MediaType.APPLICATION_JSON).content("{\"gitHubUrl\":null,\"skills\":null}")).andExpect(status().isOk()).andExpect(jsonPath("$.gitHubUrl").doesNotExist()).andExpect(jsonPath("$.skills").isEmpty()).andExpect(jsonPath("$.projectDescription").value("A compiler"));
  mvc.perform(patch("/api/v1/projects/1").contentType(MediaType.APPLICATION_JSON).content("{\"ownerId\":null}")).andExpect(status().isBadRequest());
  mvc.perform(put("/api/v1/projects/1").contentType(MediaType.APPLICATION_JSON).content("{\"projectTitle\":\"Compiler 3\",\"projectDescription\":\"Updated\",\"ownerId\":1,\"skills\":[]}")).andExpect(status().isOk()).andExpect(jsonPath("$.projectTitle").value("Compiler 3"));
  mvc.perform(get("/api/v1/projects/search").param("skill","Rust")).andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
  mvc.perform(get("/api/v1/projects/999")).andExpect(status().isNotFound());
  mvc.perform(get("/api/v1/projects/developer/999")).andExpect(status().isNotFound());
 }
}
