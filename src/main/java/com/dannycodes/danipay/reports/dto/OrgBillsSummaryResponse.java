package com.dannycodes.danipay.reports.dto;

import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class OrgBillsSummaryResponse {
	Long organizationId;
	String organizationName;
	BillsSummaryResponse total;
	List<OrgMemberBillsSummaryResponse> members;
}

