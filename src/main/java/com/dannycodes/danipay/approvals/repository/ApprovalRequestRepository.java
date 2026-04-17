package com.dannycodes.danipay.approvals.repository;

import com.dannycodes.danipay.approvals.entity.ApprovalRequest;
import com.dannycodes.danipay.approvals.entity.ApprovalStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ApprovalRequestRepository extends JpaRepository<ApprovalRequest, Long>, JpaSpecificationExecutor<ApprovalRequest> {
	List<ApprovalRequest> findByStatusOrderByCreatedAtAsc(ApprovalStatus status);
}
