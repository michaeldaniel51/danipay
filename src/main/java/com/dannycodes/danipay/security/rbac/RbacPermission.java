package com.dannycodes.danipay.security.rbac;

public final class RbacPermission {
	private RbacPermission() {
	}

	public static final String SECURITY_ADMIN = "SECURITY_ADMIN";
	public static final String AUDIT_VIEW = "AUDIT_VIEW";

	public static final String USER_READ = "USER_READ";
	public static final String USER_STATUS_UPDATE = "USER_STATUS_UPDATE";

	public static final String PARTNER_MANAGE = "PARTNER_MANAGE";
	public static final String WALLET_VIEW_ANY = "WALLET_VIEW_ANY";
	public static final String WALLET_ADJUST = "WALLET_ADJUST";
	public static final String WALLET_STATUS_UPDATE = "WALLET_STATUS_UPDATE";
	public static final String TRANSACTION_VIEW_ANY = "TRANSACTION_VIEW_ANY";
	public static final String REPORT_VIEW = "REPORT_VIEW";

	public static final String KYC_VIEW_ANY = "KYC_VIEW_ANY";
	public static final String KYC_DECIDE = "KYC_DECIDE";

	public static final String APPROVAL_VIEW = "APPROVAL_VIEW";
	public static final String APPROVAL_CREATE = "APPROVAL_CREATE";
	public static final String APPROVAL_DECIDE = "APPROVAL_DECIDE";
}
