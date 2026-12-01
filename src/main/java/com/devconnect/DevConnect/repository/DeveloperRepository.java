package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DeveloperRepository extends JpaRepository<Developer, Long> {
    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByPhoneNumberAndIdNot(String phoneNumber, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Developer> findOneById(Long id);

    @Query("""
            select distinct d from Developer d join d.skills s
            where lower(s.name) = lower(:skill)
            order by d.id
            """)
    List<Developer> findBySkill(@Param("skill") String skill);
}
