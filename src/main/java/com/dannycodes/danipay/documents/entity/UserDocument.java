package com.dannycodes.danipay.documents.entity;

import com.dannycodes.danipay.common.entity.AuditedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "user_documents", indexes = {
	@Index(name = "idx_user_documents_user", columnList = "userId")
})
public class UserDocument extends AuditedEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "userId", nullable = false)
	private Long subjectId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private DocumentCategory category;

	@Column(nullable = false, length = 80)
	private String documentType;

	@Column(nullable = false, length = 260)
	private String fileName;

	@Column(nullable = false, length = 120)
	private String contentType;

	@Column(nullable = false)
	private long sizeBytes;

	@Lob
	@Column(nullable = false)
	private byte[] content;
}
