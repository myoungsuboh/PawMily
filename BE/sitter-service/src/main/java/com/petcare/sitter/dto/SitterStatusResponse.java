package com.petcare.sitter.dto;

import com.petcare.sitter.domain.SitterStatus;
import java.util.UUID;

/**
 * 시터 등록/심사 응답.
 *
 * <p>1_spack.md:
 * <ul>
 *   <li>POST /registrations → 201: {@code {sitterId, status}}
 *   <li>PATCH /{id}/status → 200: {@code {sitterId, status}}
 * </ul>
 */
public record SitterStatusResponse(UUID sitterId, SitterStatus status) {}
