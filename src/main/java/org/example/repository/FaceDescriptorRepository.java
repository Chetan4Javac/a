package org.example.repository;

import org.example.entity.FaceDescriptor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FaceDescriptorRepository extends JpaRepository<FaceDescriptor, Long> {
}