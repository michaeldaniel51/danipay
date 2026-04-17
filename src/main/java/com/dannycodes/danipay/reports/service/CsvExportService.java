package com.dannycodes.danipay.reports.service;

import com.dannycodes.danipay.auth.dto.AdminUserResponse;
import com.dannycodes.danipay.bills.dto.AdminBillPaymentResponse;
import com.dannycodes.danipay.reports.dto.AdminBillsReportResponse;
import com.dannycodes.danipay.reports.dto.BillTypeSummaryResponse;
import com.dannycodes.danipay.reports.dto.BillsSummaryResponse;
import com.dannycodes.danipay.reports.dto.OrgBillsSummaryResponse;
import com.dannycodes.danipay.reports.dto.OrgMemberBillsSummaryResponse;
import com.dannycodes.danipay.reports.dto.PerformerSummaryResponse;
import com.dannycodes.danipay.reports.dto.TeamBillsSummaryResponse;
import com.dannycodes.danipay.wallet.dto.AdminWalletResponse;
import com.dannycodes.danipay.kyc.dto.AdminKycResponse;
import com.dannycodes.danipay.transaction.dto.TransactionResponse;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CsvExportService {

	public String adminBillsReport(AdminBillsReportResponse report) {
		StringBuilder sb = new StringBuilder();
		BillsSummaryResponse total = report.getTotal();
		sb.append("totalCount,successCount,failedCount,totalAmount,totalCashCollected\n");
		sb.append(total.getTotalCount()).append(',')
			.append(total.getSuccessCount()).append(',')
			.append(total.getFailedCount()).append(',')
			.append(csvMoney(total.getTotalAmount())).append(',')
			.append(csvMoney(total.getTotalCashCollected()))
			.append('\n');

		sb.append('\n');
		sb.append("billType,count,totalAmount\n");
		for (BillTypeSummaryResponse r : nullSafe(report.getByBillType())) {
			sb.append(csv(r.getBillType())).append(',')
				.append(r.getCount()).append(',')
				.append(csvMoney(r.getTotalAmount()))
				.append('\n');
		}
		return sb.toString();
	}

	public String orgBillsSummary(OrgBillsSummaryResponse report) {
		StringBuilder sb = new StringBuilder();
		sb.append("organizationId,organizationName,totalCount,successCount,failedCount,totalAmount,totalCashCollected\n");
		BillsSummaryResponse total = report.getTotal();
		sb.append(report.getOrganizationId()).append(',')
			.append(csv(report.getOrganizationName())).append(',')
			.append(total.getTotalCount()).append(',')
			.append(total.getSuccessCount()).append(',')
			.append(total.getFailedCount()).append(',')
			.append(csvMoney(total.getTotalAmount())).append(',')
			.append(csvMoney(total.getTotalCashCollected()))
			.append('\n');

		sb.append('\n');
		sb.append("memberId,userId,email,phoneNumber,memberRole,totalCount,successCount,failedCount,totalAmount,totalCashCollected\n");
		for (OrgMemberBillsSummaryResponse m : nullSafe(report.getMembers())) {
			sb.append(csvLong(m.getMemberId())).append(',')
				.append(csvLong(m.getUserId())).append(',')
				.append(csv(m.getEmail())).append(',')
				.append(csv(m.getPhoneNumber())).append(',')
				.append(csv(m.getMemberRole())).append(',')
				.append(m.getTotalCount()).append(',')
				.append(m.getSuccessCount()).append(',')
				.append(m.getFailedCount()).append(',')
				.append(csvMoney(m.getTotalAmount())).append(',')
				.append(csvMoney(m.getTotalCashCollected()))
				.append('\n');
		}
		return sb.toString();
	}

	public String billsSummary(BillsSummaryResponse summary) {
		StringBuilder sb = new StringBuilder();
		sb.append("totalCount,successCount,failedCount,totalAmount,totalCashCollected\n");
		sb.append(summary.getTotalCount()).append(',')
			.append(summary.getSuccessCount()).append(',')
			.append(summary.getFailedCount()).append(',')
			.append(csvMoney(summary.getTotalAmount())).append(',')
			.append(csvMoney(summary.getTotalCashCollected()))
			.append('\n');
		return sb.toString();
	}

	public String teamBillsSummary(TeamBillsSummaryResponse report) {
		StringBuilder sb = new StringBuilder();
		sb.append("totalCount,successCount,failedCount,totalAmount,totalCashCollected\n");
		BillsSummaryResponse total = report.getTotal();
		sb.append(total.getTotalCount()).append(',')
			.append(total.getSuccessCount()).append(',')
			.append(total.getFailedCount()).append(',')
			.append(csvMoney(total.getTotalAmount())).append(',')
			.append(csvMoney(total.getTotalCashCollected()))
			.append('\n');

		sb.append('\n');
		sb.append("userId,count,totalAmount,totalCashCollected\n");
		for (PerformerSummaryResponse p : nullSafe(report.getPerformers())) {
			sb.append(csvLong(p.getUserId())).append(',')
				.append(p.getCount()).append(',')
				.append(csvMoney(p.getTotalAmount())).append(',')
				.append(csvMoney(p.getTotalCashCollected()))
				.append('\n');
		}
		return sb.toString();
	}

	public String users(List<AdminUserResponse> rows) {
		StringBuilder sb = new StringBuilder();
		sb.append("id,email,phoneNumber,firstName,lastName,middleName,status,legacyRole,emailVerified,phoneVerified,createdAt,updatedAt,createdBy,updatedBy\n");
		for (AdminUserResponse u : nullSafe(rows)) {
			sb.append(u.getId()).append(',')
				.append(csv(u.getEmail())).append(',')
				.append(csv(u.getPhoneNumber())).append(',')
				.append(csv(u.getFirstName())).append(',')
				.append(csv(u.getLastName())).append(',')
				.append(csv(u.getMiddleName())).append(',')
				.append(csv(u.getStatus())).append(',')
				.append(csv(u.getLegacyRole())).append(',')
				.append(u.isEmailVerified()).append(',')
				.append(u.isPhoneVerified()).append(',')
				.append(csvInstant(u.getCreatedAt())).append(',')
				.append(csvInstant(u.getUpdatedAt())).append(',')
				.append(csvLong(u.getCreatedBy())).append(',')
				.append(csvLong(u.getUpdatedBy()))
				.append('\n');
		}
		return sb.toString();
	}

	public String wallets(List<AdminWalletResponse> rows) {
		StringBuilder sb = new StringBuilder();
		sb.append("id,userId,currency,category,balance,status,fineractAccountId,createdAt,updatedAt,createdBy,updatedBy\n");
		for (AdminWalletResponse w : nullSafe(rows)) {
			sb.append(w.getId()).append(',')
				.append(w.getUserId()).append(',')
				.append(csv(w.getCurrency())).append(',')
				.append(csv(w.getCategory())).append(',')
				.append(csvMoney(w.getBalance())).append(',')
				.append(csv(w.getStatus())).append(',')
				.append(csv(w.getFineractAccountId())).append(',')
				.append(csvInstant(w.getCreatedAt())).append(',')
				.append(csvInstant(w.getUpdatedAt())).append(',')
				.append(csvLong(w.getCreatedBy())).append(',')
				.append(csvLong(w.getUpdatedBy()))
				.append('\n');
		}
		return sb.toString();
	}

	public String transactions(List<TransactionResponse> rows) {
		StringBuilder sb = new StringBuilder();
		sb.append("id,reference,type,status,amount,currency,fromWalletId,toWalletId,narration,createdAt\n");
		for (TransactionResponse t : nullSafe(rows)) {
			sb.append(t.getId()).append(',')
				.append(csv(t.getReference())).append(',')
				.append(csv(t.getType())).append(',')
				.append(csv(t.getStatus())).append(',')
				.append(csvMoney(t.getAmount())).append(',')
				.append(csv(t.getCurrency())).append(',')
				.append(csvLong(t.getFromWalletId())).append(',')
				.append(csvLong(t.getToWalletId())).append(',')
				.append(csv(t.getNarration())).append(',')
				.append(csvInstant(t.getCreatedAt()))
				.append('\n');
		}
		return sb.toString();
	}

	public String billPayments(List<AdminBillPaymentResponse> rows) {
		StringBuilder sb = new StringBuilder();
		sb.append("id,reference,billType,provider,payerType,performedByUserId,phoneNumber,network,serviceId,variationCode,customerId,amount,cashCollectedAmount,cashCollectedCurrency,status,providerReference,createdAt\n");
		for (AdminBillPaymentResponse b : nullSafe(rows)) {
			sb.append(b.getId()).append(',')
				.append(csv(b.getReference())).append(',')
				.append(csv(b.getBillType())).append(',')
				.append(csv(b.getProvider())).append(',')
				.append(csv(b.getPayerType())).append(',')
				.append(csvLong(b.getPerformedByUserId())).append(',')
				.append(csv(b.getPhoneNumber())).append(',')
				.append(csv(b.getNetwork())).append(',')
				.append(csv(b.getServiceId())).append(',')
				.append(csv(b.getVariationCode())).append(',')
				.append(csv(b.getCustomerId())).append(',')
				.append(csvMoney(b.getAmount())).append(',')
				.append(csvMoney(b.getCashCollectedAmount())).append(',')
				.append(csv(b.getCashCollectedCurrency())).append(',')
				.append(csv(b.getStatus())).append(',')
				.append(csv(b.getProviderReference())).append(',')
				.append(csvInstant(b.getCreatedAt()))
				.append('\n');
		}
		return sb.toString();
	}

	public String kyc(List<AdminKycResponse> rows) {
		StringBuilder sb = new StringBuilder();
		sb.append("id,userId,userEmail,userPhoneNumber,status,method,fullName,dateOfBirth,address,bvnLast4,ninLast4,passportLast4,passportImageUrl,verificationAttempts,nextVerificationAt,lastVerificationAt,lastVerificationError,createdAt,updatedAt,createdBy,updatedBy\n");
		for (AdminKycResponse k : nullSafe(rows)) {
			sb.append(k.getId()).append(',')
				.append(k.getUserId()).append(',')
				.append(csv(k.getUserEmail())).append(',')
				.append(csv(k.getUserPhoneNumber())).append(',')
				.append(csv(k.getStatus())).append(',')
				.append(csv(k.getMethod())).append(',')
				.append(csv(k.getFullName())).append(',')
				.append(csv(k.getDateOfBirth() == null ? null : k.getDateOfBirth().toString())).append(',')
				.append(csv(k.getAddress())).append(',')
				.append(csv(k.getBvnLast4())).append(',')
				.append(csv(k.getNinLast4())).append(',')
				.append(csv(k.getPassportLast4())).append(',')
				.append(csv(k.getPassportImageUrl())).append(',')
				.append(k.getVerificationAttempts()).append(',')
				.append(csvInstant(k.getNextVerificationAt())).append(',')
				.append(csvInstant(k.getLastVerificationAt())).append(',')
				.append(csv(k.getLastVerificationError())).append(',')
				.append(csvInstant(k.getCreatedAt())).append(',')
				.append(csvInstant(k.getUpdatedAt())).append(',')
				.append(csvLong(k.getCreatedBy())).append(',')
				.append(csvLong(k.getUpdatedBy()))
				.append('\n');
		}
		return sb.toString();
	}

	private String csv(String s) {
		if (s == null) {
			return "";
		}
		String escaped = s.replace("\"", "\"\"");
		return "\"" + escaped + "\"";
	}

	private String csvInstant(Instant t) {
		return csv(t == null ? null : t.toString());
	}

	private String csvLong(Long v) {
		return v == null ? "" : String.valueOf(v);
	}

	private String csvMoney(BigDecimal v) {
		return v == null ? "" : v.toPlainString();
	}

	private <T> List<T> nullSafe(List<T> list) {
		return list == null ? List.of() : list;
	}
}
