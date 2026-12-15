package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // ─── Derived Query Methods ────────────────────────────────────

    /** Projects owned by a developer (owner_id foreign key). */
    List<Project> findByOwner_DeveloperId(Long developerId);

    /** Number of projects a developer owns, used for the developer response DTO. */
    long countByOwner_DeveloperId(Long developerId);

    // ─── Custom JPQL ──────────────────────────────────────────────

    /**
     * Skill search across the project_tech_stack join table.
     * DISTINCT keeps a project with several matching stack rows out of the
     * result more than once.
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> findBySkillName(@Param("skillName") String skillName);

    /**
     * "Projects for a developer" using the relationship the model defines:
     * a developer is linked to a project either as its owner (projects.owner_id)
     * or as a member (project_members.developer_id). Both paths are covered, and
     * DISTINCT collapses the duplicates the member join can produce.
     */
    @Query("""
            SELECT DISTINCT p FROM Project p
            LEFT JOIN p.members m
            WHERE p.owner.developerId = :developerId
               OR m.developer.developerId = :developerId
            """)
    List<Project> findByDeveloperId(@Param("developerId") Long developerId);
}
