package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    @Query("select distinct p from Project p join p.skills s where lower(s.name) = lower(:skill)")
    List<Project> findBySkillName(@Param("skill") String skill);

    @Query("select distinct p from Project p left join p.members m " +
            "where p.owner.developerId = :developerId or m.developer.developerId = :developerId")
    List<Project> findByDeveloperId(@Param("developerId") Long developerId);
}
