package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DeveloperRepository extends JpaRepository<Developer, Long> {
    boolean existsByEmailOrPhoneNumber(String email, String phoneNumber);
    boolean existsByEmailAndDeveloperIdNot(String email, Long developerId);
    boolean existsByPhoneNumberAndDeveloperIdNot(String phoneNumber, Long developerId);
    boolean existsByLinkedInURLAndDeveloperIdNot(String linkedInURL, Long developerId);
    boolean existsByGithubInURLAndDeveloperIdNot(String githubInURL, Long developerId);
    boolean existsByLinkedInURL(String linkedInURL);
    boolean existsByGithubInURL(String githubInURL);

    @Query("select distinct d from Developer d join d.skills s where lower(s.name) = lower(:skill)")
    List<Developer> findBySkillName(@Param("skill") String skill);
}
