package com.moe.myfamilybudget.domain.goals.core.persistence;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import com.moe.myfamilybudget.infra.jpa.workspace.WorkspaceContext;

import org.springframework.stereotype.Component;

import com.moe.myfamilybudget.domain.goals.calculation.ObjectifsParameters;
import com.moe.myfamilybudget.domain.goals.port.ObjectifsSettingsStore;

/**
 * Implémentation JPA de {@link ObjectifsSettingsStore} : une seule ligne, remplacée à chaque
 * enregistrement (même approche que {@code JpaLoanAdviceSettingsStore}).
 */
@Component
public class JpaObjectifsSettingsStore implements ObjectifsSettingsStore {

    private static final String SETTINGS_ID = "current";

    private final ObjectifsSettingsRepository repository;

    public JpaObjectifsSettingsStore(ObjectifsSettingsRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<ObjectifsParameters> load() {
        UUID workspaceId = WorkspaceContext.requireCurrentWorkspaceId();
        return repository.findByWorkspaceId(workspaceId)
                .map(e -> new ObjectifsParameters(e.getSecureHorizonMonths(), e.getLiquidHorizonMonths()));
    }

    @Override
    public void save(ObjectifsParameters parameters) {
        UUID workspaceId = WorkspaceContext.requireCurrentWorkspaceId();
        ObjectifsSettingsEntity entity = new ObjectifsSettingsEntity(
                workspaceId.toString(), parameters.secureHorizonMonths(), parameters.liquidHorizonMonths(), Instant.now());
        entity.setWorkspaceId(workspaceId);
        repository.save(entity);
    }

    @Override
    public void clear() {
        UUID workspaceId = WorkspaceContext.requireCurrentWorkspaceId();
        repository.deleteByWorkspaceId(workspaceId);
    }
}
