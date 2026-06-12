package com.salonos.repository;

import com.salonos.domain.StaffMember;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StaffMemberRepository extends JpaRepository<StaffMember, UUID> {
    List<StaffMember> findBySalonIdAndActiveTrue(UUID salonId);
}
