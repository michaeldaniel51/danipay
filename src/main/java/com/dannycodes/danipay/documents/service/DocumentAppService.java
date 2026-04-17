package com.dannycodes.danipay.documents.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.documents.dto.DocumentResponse;
import com.dannycodes.danipay.documents.entity.UserDocument;
import com.dannycodes.danipay.security.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class DocumentAppService {

	private final DocumentService documentService;
	private final AuditService auditService;

	public DocumentResponse uploadPassportPhoto(MultipartFile file, HttpServletRequest httpRequest) {
		Long subjectId = CurrentUser.id();
		UserDocument saved = documentService.uploadPassportPhoto(subjectId, file);
		auditService.log(subjectId, "DOCUMENT_UPLOAD_PASSPORT", "UserDocument", String.valueOf(saved.getId()), httpRequest, Map.of(
			"category", saved.getCategory().name(),
			"documentType", saved.getDocumentType()
		));
		return toResponse(saved);
	}

	public DocumentResponse uploadDocument(String documentType, MultipartFile file, HttpServletRequest httpRequest) {
		Long subjectId = CurrentUser.id();
		UserDocument saved = documentService.uploadDocument(subjectId, documentType, file);
		auditService.log(subjectId, "DOCUMENT_UPLOAD", "UserDocument", String.valueOf(saved.getId()), httpRequest, Map.of(
			"category", saved.getCategory().name(),
			"documentType", saved.getDocumentType()
		));
		return toResponse(saved);
	}

	public List<DocumentResponse> listMyDocuments(HttpServletRequest httpRequest) {
		Long subjectId = CurrentUser.id();
		List<DocumentResponse> documents = documentService.listMyDocuments(subjectId).stream().map(this::toResponse).toList();
		auditService.log(subjectId, "DOCUMENT_LIST", "UserDocument", null, httpRequest, Map.of("count", documents.size()));
		return documents;
	}

	public DocumentResponse getMyDocument(Long documentId, HttpServletRequest httpRequest) {
		Long subjectId = CurrentUser.id();
		UserDocument document = documentService.getMyDocument(subjectId, documentId);
		auditService.log(subjectId, "DOCUMENT_VIEW", "UserDocument", String.valueOf(documentId), httpRequest, Map.of());
		return toResponse(document);
	}

	public DocumentContent downloadMyDocument(Long documentId, HttpServletRequest httpRequest) {
		Long subjectId = CurrentUser.id();
		UserDocument document = documentService.getMyDocument(subjectId, documentId);
		auditService.log(subjectId, "DOCUMENT_DOWNLOAD", "UserDocument", String.valueOf(documentId), httpRequest, Map.of(
			"contentType", document.getContentType(),
			"sizeBytes", document.getSizeBytes()
		));
		return new DocumentContent(document.getFileName(), document.getContentType(), document.getContent());
	}

	public Map<String, Object> deleteMyDocument(Long documentId, HttpServletRequest httpRequest) {
		Long subjectId = CurrentUser.id();
		documentService.deleteMyDocument(subjectId, documentId);
		auditService.log(subjectId, "DOCUMENT_DELETE", "UserDocument", String.valueOf(documentId), httpRequest, Map.of());
		return Map.of("success", true);
	}

	private DocumentResponse toResponse(UserDocument document) {
		return DocumentResponse.builder()
			.id(document.getId())
			.userId(document.getSubjectId())
			.category(document.getCategory().name())
			.documentType(document.getDocumentType())
			.fileName(document.getFileName())
			.contentType(document.getContentType())
			.sizeBytes(document.getSizeBytes())
			.downloadUrl("/api/documents/" + document.getId() + "/content")
			.createdAt(document.getCreatedAt())
			.build();
	}

	public record DocumentContent(String fileName, String contentType, byte[] content) {
	}
}
