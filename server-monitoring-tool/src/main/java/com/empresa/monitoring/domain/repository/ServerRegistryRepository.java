package com.empresa.monitoring.domain.repository;

import com.empresa.monitoring.domain.entity.ServerRegistry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ServerRegistryRepository extends JpaRepository<ServerRegistry, UUID> {

    List<ServerRegistry> findAllByActiveTrue();

    List<ServerRegistry> findAllByActiveTrueAndDbType(String dbType);

    List<ServerRegistry> findAllByDbType(String dbType);

    boolean existsByName(String name);
}
