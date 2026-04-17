package com.dannycodes.danipay.reports.dto;

import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class AdminBillsReportResponse {
	BillsSummaryResponse total;
	List<BillTypeSummaryResponse> byBillType;
}

