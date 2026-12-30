package com.moe.myfamilybudget.domain.goals.core.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.moe.myfamilybudget.domain.goals.calculation.ObjectifsParameters;
import com.moe.myfamilybudget.infra.jpa.workspace.MissingWorkspaceContextException;
import com.moe.myfamilybudget.infra.jpa.workspace.WorkspaceContext;

class JpaObjectifsSettingsStoreTest {

    private static final UUID WORKSPACE_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    private ObjectifsSettingsRepository repository;
    private JpaObjectifsSettingsStore store;

    @BeforeEach
    void setUp() {
        repository = mock(ObjectifsSettingsRepository.class);
        store = new JpaObjectifsSettingsStore(repository);
    }

    @Test
    @DisplayName("load() est vide quand aucune ligne n'est enregistrée pour le Workspace")
    void testLoadEmpty() {
        when(repository.findByWorkspaceId(WORKSPACE_ID)).thenReturn(Optional.empty());

        WorkspaceContext.runInWorkspace(WORKSPACE_ID, () ->
                assertThat(store.load()).isEmpty());
    }

    @Test
    @DisplayName("load() reconstruit les paramètres depuis la ligne du Workspace courant")
    void testLoadExisting() {
        when(repository.findByWorkspaceId(WORKSPACE_ID))
                .thenReturn(Optional.of(new ObjectifsSettingsEntity(
                        WORKSPACE_ID.toString(), 24, null, Instant.now())));

        WorkspaceContext.runInWorkspace(WORKSPACE_ID, () ->
                assertThat(store.load()).contains(new ObjectifsParameters(24, null)));
    }

    @Test
    @DisplayName("save() écrit la ligne scopée par Workspace")
    void testSave() {
        WorkspaceContext.runInWorkspace(WORKSPACE_ID, () ->
                store.save(new ObjectifsParameters(18, 4)));

        ArgumentCaptor<ObjectifsSettingsEntity> captor = ArgumentCaptor.forClass(ObjectifsSettingsEntity.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(WORKSPACE_ID.toString());
        assertThat(captor.getValue().getWorkspaceId()).isEqualTo(WORKSPACE_ID);
        assertThat(captor.getValue().getSecureHorizonMonths()).isEqualTo(18);
        assertThat(captor.getValue().getLiquidHorizonMonths()).isEqualTo(4);
        assertThat(captor.getValue().getUpdatedAt()).isNotNull();
    }

    @Test
    @DisplayName("clear() supprime la ligne du Workspace courant")
    void testClear() {
        WorkspaceContext.runInWorkspace(WORKSPACE_ID, store::clear);

        verify(repository).deleteByWorkspaceId(WORKSPACE_ID);
    }

    @Test
    @DisplayName("échoue immédiatement sans WorkspaceContext")
    void testFailsFastWithoutContext() {
        assertThatThrownBy(store::load).isInstanceOf(MissingWorkspaceContextException.class);
    }
}
