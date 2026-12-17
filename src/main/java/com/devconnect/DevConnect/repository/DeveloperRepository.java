package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    // Same checks for updates: the developer being edited must not count as a duplicate of itself.
    boolean existsByEmailIgnoreCaseAndDeveloperIdNot(String email, Long developerId);

    boolean existsByPhoneNumberAndDeveloperIdNot(String phoneNumber, Long developerId);

    // DISTINCT because a developer matching through the join must only appear once.
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s "
            + "WHERE LOWER(s.name) = LOWER(:skillName) ORDER BY d.developerId")
    List<Developer> findBySkillName(@Param("skillName") String skillName);
}
