package com.ravan.ledgercore.tenant.model;

import com.ravan.ledgercore.common.domain.Auditable;
import com.ravan.ledgercore.common.security.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "memberships", uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "user_id"}))
@Getter
@Setter
@NoArgsConstructor
public class Membership extends Auditable {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Version
    private long version;

    public Membership(UUID tenantId, UUID userId, Role role) {
        this.tenantId = tenantId;
        this.userId = userId;
        this.role = role;
    }
}
