package com.salonos.repository;

import com.salonos.entity.StaffMember;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StaffMemberRepository extends JpaRepository<StaffMember, UUID> {
    List<StaffMember> findBySalonIdAndActiveTrue(UUID salonId);

    List<StaffMember> findBySalonId(UUID salonId);
}
