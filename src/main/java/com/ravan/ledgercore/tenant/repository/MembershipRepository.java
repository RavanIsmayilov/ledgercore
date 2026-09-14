package com.ravan.ledgercore.tenant.repository;

import com.ravan.ledgercore.tenant.model.Membership;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface MembershipRepository extends JpaRepository<Membership, UUID> {
    Optional<Membership> findByTenantIdAndUserId(UUID tenantId, UUID userId);

    Page<Membership> findByTenantId(UUID tenantId, Pageable pageable);

    Page<Membership> findByUserId(UUID userId, Pageable pageable);

    boolean existsByTenantIdAndUserId(UUID tenantId, UUID userId);
}
