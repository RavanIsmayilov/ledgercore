package com.ravan.ledgercore.tenant.web;

import com.ravan.ledgercore.common.security.Role;
import com.ravan.ledgercore.common.web.PageResponse;
import com.ravan.ledgercore.identity.model.User;
import com.ravan.ledgercore.identity.service.UserService;
import com.ravan.ledgercore.tenant.dto.InviteMemberRequest;
import com.ravan.ledgercore.tenant.dto.MembershipResponse;
import com.ravan.ledgercore.tenant.model.Membership;
import com.ravan.ledgercore.tenant.service.MembershipService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants/{tenantId}/memberships")
public class MembershipController {

    private final MembershipService membershipService;
    private final UserService userService;

    public MembershipController(MembershipService membershipService, UserService userService) {
        this.membershipService = membershipService;
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@tenantSecurity.hasRole(#tenantId, 'OWNER', 'ADMIN')")
    public MembershipResponse invite(@PathVariable UUID tenantId, @Valid @RequestBody InviteMemberRequest request) {
        Membership membership = membershipService.invite(tenantId, request.email(), request.role());
        return toResponse(membership);
    }

    @GetMapping
    @PreAuthorize("@tenantSecurity.isMember(#tenantId)")
    public PageResponse<MembershipResponse> list(@PathVariable UUID tenantId, Pageable pageable) {
        Page<Membership> page = membershipService.listByTenant(tenantId, pageable);
        return PageResponse.from(page.map(this::toResponse));
    }

    @PatchMapping("/{membershipId}")
    @PreAuthorize("@tenantSecurity.hasRole(#tenantId, 'OWNER', 'ADMIN')")
    public MembershipResponse updateRole(@PathVariable UUID tenantId, @PathVariable UUID membershipId,
                                          @RequestParam Role role) {
        return toResponse(membershipService.updateRole(tenantId, membershipId, role));
    }

    private MembershipResponse toResponse(Membership membership) {
        User user = userService.getById(membership.getUserId());
        return new MembershipResponse(membership.getId(), membership.getTenantId(), membership.getUserId(),
                user.getEmail(), membership.getRole(), membership.getCreatedAt());
    }
}
