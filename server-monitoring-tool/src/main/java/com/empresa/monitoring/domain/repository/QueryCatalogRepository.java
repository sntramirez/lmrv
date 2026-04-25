package com.empresa.monitoring.domain.repository;

import com.empresa.monitoring.domain.entity.QueryCatalog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface QueryCatalogRepository extends JpaRepository<QueryCatalog, UUID> {

    List<QueryCatalog> findAllByActiveTrueOrderByDisplayOrder();

    List<QueryCatalog> findAllByActiveTrueAndTargetDbTypeIn(List<String> targetDbTypes);

    boolean existsByName(String name);
}
