package com.dannycodes.danipay.security;

public final class ActorIds {

	private ActorIds() {
	}

	public static boolean isClientSubjectId(Long subjectId) {
		return subjectId != null && subjectId < 0;
	}

	public static Long toClientSubjectId(Long clientId) {
		if (clientId == null || clientId <= 0) {
			throw new IllegalArgumentException("clientId must be positive");
		}
		return -clientId;
	}

	public static Long toClientId(Long subjectId) {
		if (!isClientSubjectId(subjectId)) {
			throw new IllegalArgumentException("subjectId is not a client id");
		}
		return -subjectId;
	}
}
