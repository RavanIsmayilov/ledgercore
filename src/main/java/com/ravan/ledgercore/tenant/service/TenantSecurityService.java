package com.ravan.ledgercore.tenant.service;

import com.ravan.ledgercore.common.exception.ForbiddenException;
import com.ravan.ledgercore.common.security.CurrentUser;
import com.ravan.ledgercore.common.security.Role;
import com.ravan.ledgercore.tenant.model.Membership;
import com.ravan.ledgercore.tenant.repository.MembershipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("tenantSecurity")
@Transactional(readOnly = true)
public class TenantSecurityService {

    private final MembershipRepository membershipRepository;

    public TenantSecurityService(MembershipRepository membershipRepository) {
        this.membershipRepository = membershipRepository;
    }

    public boolean hasRole(UUID tenantId, String... roles) {
        Set<Role> allowed = Arrays.stream(roles).map(Role::valueOf).collect(Collectors.toSet());
        UUID userId = CurrentUser.userId();
        return membershipRepository.findByTenantIdAndUserId(tenantId, userId)
                .map(m -> allowed.contains(m.getRole()))
                .orElse(false);
    }

    public boolean isMember(UUID tenantId) {
        return membershipRepository.existsByTenantIdAndUserId(tenantId, CurrentUser.userId());
    }

    public Membership requireMembership(UUID tenantId) {
        return membershipRepository.findByTenantIdAndUserId(tenantId, CurrentUser.userId())
                .orElseThrow(() -> new ForbiddenException("Not a member of tenant " + tenantId));
    }
}
