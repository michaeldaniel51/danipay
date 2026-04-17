package com.dannycodes.danipay.approvals.dto;

import lombok.Data;

@Data
public class TransactionReversalApprovalRequest {
	private String transactionReference;
	private String note;
}

