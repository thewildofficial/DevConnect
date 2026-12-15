package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    // ─── Methods Inherited from JpaRepository ────────────────────
    // save, findById, findAll, deleteById, existsById, count, deleteAll

    // ─── Derived Query Methods ────────────────────────────────────
    // Spring reads the method NAME and generates SQL automatically.

    /** SELECT * FROM developers WHERE developer_email = ? */
    Optional<Developer> findByEmail(String email);

    /** SELECT COUNT(*) FROM developers WHERE developer_email = ? */
    boolean existsByEmail(String email);

    /** SELECT COUNT(*) FROM developers WHERE developer_phone_number = ? */
    boolean existsByPhoneNumber(String phoneNumber);

    /** SELECT COUNT(*) FROM developers WHERE developer_email = ? OR developer_phone_number = ? */
    boolean existsByEmailOrPhoneNumber(String email, String phoneNumber);

    /** Duplicate check for PUT: does another developer already hold this email? */
    boolean existsByEmailAndDeveloperIdNot(String email, Long developerId);

    /** Duplicate check for PUT: does another developer already hold this phone number? */
    boolean existsByPhoneNumberAndDeveloperIdNot(String phoneNumber, Long developerId);

    // ─── Custom JPQL ──────────────────────────────────────────────

    /**
     * Skill search across the developer_skills join table.
     * JPQL uses entity/property names: Developer.skills -> Skill.name.
     * DISTINCT is required because a developer can match more than one row of
     * the join, and the same developer must never appear twice in the result.
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Developer> findBySkillName(@Param("skillName") String skillName);
}
