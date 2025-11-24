package org.example.repository;

import org.example.entity.VisitSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VisitSessionRepository extends JpaRepository<VisitSession, Long> {
}