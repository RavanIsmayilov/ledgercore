package com.ravan.ledgercore.tenant.service;

import com.ravan.ledgercore.audit.service.AuditService;
import com.ravan.ledgercore.common.exception.ConflictException;
import com.ravan.ledgercore.common.security.CurrentUser;
import com.ravan.ledgercore.common.security.Role;
import com.ravan.ledgercore.identity.model.User;
import com.ravan.ledgercore.identity.repository.UserRepository;
import com.ravan.ledgercore.tenant.model.Membership;
import com.ravan.ledgercore.tenant.repository.MembershipRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class MembershipService {

    private final MembershipRepository membershipRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public MembershipService(MembershipRepository membershipRepository, UserRepository userRepository,
                              AuditService auditService) {
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    public Membership invite(UUID tenantId, String email, Role role) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new com.ravan.ledgercore.common.exception.NotFoundException(
                        "No registered user with email " + email));
        if (membershipRepository.existsByTenantIdAndUserId(tenantId, user.getId())) {
            throw new ConflictException("ALREADY_MEMBER", "User is already a member of this tenant");
        }
        Membership membership = membershipRepository.save(new Membership(tenantId, user.getId(), role));
        auditService.record(tenantId, CurrentUser.userId(), "MEMBER_INVITED", "MEMBERSHIP", membership.getId(),
                Map.of("invitedUserId", user.getId().toString(), "role", role.name()));
        return membership;
    }

    @Transactional(readOnly = true)
    public Page<Membership> listByTenant(UUID tenantId, Pageable pageable) {
        return membershipRepository.findByTenantId(tenantId, pageable);
    }

    public Membership updateRole(UUID tenantId, UUID membershipId, Role role) {
        Membership membership = membershipRepository.findById(membershipId)
                .filter(m -> m.getTenantId().equals(tenantId))
                .orElseThrow(() -> new com.ravan.ledgercore.common.exception.NotFoundException(
                        "Membership not found: " + membershipId));
        Role previous = membership.getRole();
        membership.setRole(role);
        auditService.record(tenantId, CurrentUser.userId(), "MEMBER_ROLE_CHANGED", "MEMBERSHIP", membership.getId(),
                Map.of("previousRole", previous.name(), "newRole", role.name()));
        return membership;
    }
}
