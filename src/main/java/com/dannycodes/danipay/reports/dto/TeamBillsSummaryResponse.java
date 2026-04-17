package com.dannycodes.danipay.reports.dto;

import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TeamBillsSummaryResponse {
	BillsSummaryResponse total;
	List<PerformerSummaryResponse> performers;
}

