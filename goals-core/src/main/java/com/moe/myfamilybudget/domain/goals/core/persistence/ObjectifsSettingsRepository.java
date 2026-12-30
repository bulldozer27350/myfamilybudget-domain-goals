package com.moe.myfamilybudget.domain.goals.core.persistence;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ObjectifsSettingsRepository extends JpaRepository<ObjectifsSettingsEntity, String> {

    Optional<ObjectifsSettingsEntity> findByWorkspaceId(UUID workspaceId);

    void deleteByWorkspaceId(UUID workspaceId);
}
