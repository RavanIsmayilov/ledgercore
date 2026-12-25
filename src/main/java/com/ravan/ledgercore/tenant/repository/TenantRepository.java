package com.ravan.ledgercore.tenant.repository;

import com.ravan.ledgercore.tenant.model.Tenant;
import com.ravan.ledgercore.tenant.dto.WorkspaceResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TenantRepository extends JpaRepository<Tenant, UUID> {
    @Query("""
            select new com.ravan.ledgercore.tenant.dto.WorkspaceResponse(t.id, t.name, t.slug, t.baseCurrency, m.role)
            from Tenant t join Membership m on m.tenantId = t.id
            where m.userId = :userId
            order by m.createdAt
            """)
    List<WorkspaceResponse> findWorkspacesOf(@Param("userId") UUID userId);

    Optional<Tenant> findBySlug(String slug);

    boolean existsBySlug(String slug);
}
