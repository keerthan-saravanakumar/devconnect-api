package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // One owner cannot have two projects with the same title.
    boolean existsByOwner_DeveloperIdAndProjectTitleIgnoreCase(Long ownerId, String projectTitle);

    boolean existsByOwner_DeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
            Long ownerId, String projectTitle, Long projectId);

    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s "
            + "WHERE LOWER(s.name) = LOWER(:skillName) ORDER BY p.projectId")
    List<Project> findByTechStackSkillName(@Param("skillName") String skillName);

    // Projects the developer owns or has joined as a member. EXISTS (rather than a join
    // on members) keeps each project to a single row no matter how many members it has.
    @Query("SELECT p FROM Project p WHERE p.owner.developerId = :developerId "
            + "OR EXISTS (SELECT 1 FROM ProjectMember pm "
            + "WHERE pm.project = p AND pm.developer.developerId = :developerId) "
            + "ORDER BY p.projectId")
    List<Project> findByDeveloperId(@Param("developerId") Long developerId);
}
