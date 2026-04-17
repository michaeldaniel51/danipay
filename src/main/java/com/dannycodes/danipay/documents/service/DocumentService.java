package com.dannycodes.danipay.documents.service;

import com.dannycodes.danipay.common.web.NotFoundException;
import com.dannycodes.danipay.documents.entity.DocumentCategory;
import com.dannycodes.danipay.documents.entity.UserDocument;
import com.dannycodes.danipay.documents.repository.UserDocumentRepository;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class DocumentService {

	private static final Set<String> PASSPORT_CONTENT_TYPES = Set.of("image/jpeg", "image/jpg", "image/png", "image/webp");
	private static final Set<String> DOCUMENT_CONTENT_TYPES = Set.of("application/pdf", "image/jpeg", "image/jpg", "image/png", "image/webp");

	private final UserDocumentRepository userDocumentRepository;

	@Value("${danipay.documents.maxFileSizeBytes:5242880}")
	private long maxFileSizeBytes;

	@Transactional
	public UserDocument uploadPassportPhoto(Long subjectId, MultipartFile file) {
		return saveDocument(subjectId, DocumentCategory.PASSPORT_PHOTO, "PASSPORT_PHOTO", file);
	}

	@Transactional
	public UserDocument uploadDocument(Long subjectId, String documentType, MultipartFile file) {
		if (documentType == null || documentType.isBlank()) {
			throw new IllegalArgumentException("documentType is required");
		}
		return saveDocument(subjectId, DocumentCategory.DOCUMENT, documentType.trim().toUpperCase(Locale.ROOT), file);
	}

	@Transactional(readOnly = true)
	public List<UserDocument> listMyDocuments(Long subjectId) {
		return userDocumentRepository.findAllBySubjectIdOrderByCreatedAtDesc(subjectId);
	}

	@Transactional(readOnly = true)
	public UserDocument getMyDocument(Long subjectId, Long documentId) {
		return userDocumentRepository.findByIdAndSubjectId(documentId, subjectId)
			.orElseThrow(() -> new NotFoundException("Document not found: " + documentId));
	}

	@Transactional
	public void deleteMyDocument(Long subjectId, Long documentId) {
		UserDocument document = getMyDocument(subjectId, documentId);
		userDocumentRepository.delete(document);
	}

	private UserDocument saveDocument(Long subjectId, DocumentCategory category, String documentType, MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new IllegalArgumentException("file is required");
		}
		if (file.getSize() > maxFileSizeBytes) {
			throw new IllegalArgumentException("file exceeds max size of " + maxFileSizeBytes + " bytes");
		}

		String normalizedContentType = normalizeContentType(file.getContentType());
		validateContentType(category, normalizedContentType);
		String fileName = normalizeFileName(file.getOriginalFilename());
		byte[] content = readBytes(file);

		UserDocument document = UserDocument.builder()
			.subjectId(subjectId)
			.category(category)
			.documentType(documentType)
			.fileName(fileName)
			.contentType(normalizedContentType)
			.sizeBytes(file.getSize())
			.content(content)
			.build();
		return userDocumentRepository.save(document);
	}

	private void validateContentType(DocumentCategory category, String contentType) {
		if (category == DocumentCategory.PASSPORT_PHOTO && !PASSPORT_CONTENT_TYPES.contains(contentType)) {
			throw new IllegalArgumentException("passport photo must be JPG, PNG or WEBP");
		}
		if (category == DocumentCategory.DOCUMENT && !DOCUMENT_CONTENT_TYPES.contains(contentType)) {
			throw new IllegalArgumentException("document must be PDF, JPG, PNG or WEBP");
		}
	}

	private String normalizeContentType(String contentType) {
		if (contentType == null || contentType.isBlank()) {
			throw new IllegalArgumentException("file content type is required");
		}
		String normalized = contentType.trim().toLowerCase(Locale.ROOT);
		int separator = normalized.indexOf(';');
		if (separator > 0) {
			normalized = normalized.substring(0, separator).trim();
		}
		return normalized;
	}

	private String normalizeFileName(String originalFilename) {
		String fallback = "document";
		if (originalFilename == null || originalFilename.isBlank()) {
			return fallback;
		}
		String normalized = originalFilename.replace("\\", "/");
		int index = normalized.lastIndexOf('/');
		String fileName = index >= 0 ? normalized.substring(index + 1) : normalized;
		fileName = fileName.trim();
		if (fileName.isEmpty()) {
			return fallback;
		}
		if (fileName.length() > 260) {
			return fileName.substring(fileName.length() - 260);
		}
		return fileName;
	}

	private byte[] readBytes(MultipartFile file) {
		try {
			return file.getBytes();
		} catch (IOException ex) {
			throw new IllegalArgumentException("unable to read uploaded file");
		}
	}
}
