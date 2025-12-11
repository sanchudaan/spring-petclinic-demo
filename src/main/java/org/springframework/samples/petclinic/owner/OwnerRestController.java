/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.owner;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for Owner search operations. Provides JSON API endpoints for the
 * API-first architecture.
 *
 * @author Devin AI
 */
@RestController
@RequestMapping("/api/owners")
class OwnerRestController {

	private static final int DEFAULT_PAGE_SIZE = 5;

	private final OwnerRepository owners;

	public OwnerRestController(OwnerRepository owners) {
		this.owners = owners;
	}

	@GetMapping
	public OwnerSearchResponse searchOwners(@RequestParam(defaultValue = "") String lastName,
			@RequestParam(defaultValue = "1") int page) {
		Page<Owner> ownersPage = findPaginatedForOwnersLastName(page, lastName);

		List<OwnerDto> ownerDtos = ownersPage.getContent().stream().map(OwnerDto::new).toList();

		return new OwnerSearchResponse(ownerDtos, page, ownersPage.getTotalPages(), ownersPage.getTotalElements());
	}

	private Page<Owner> findPaginatedForOwnersLastName(int page, String lastName) {
		Pageable pageable = PageRequest.of(page - 1, DEFAULT_PAGE_SIZE);
		return owners.findByLastNameStartingWith(lastName, pageable);
	}

	public static class OwnerSearchResponse {

		private List<OwnerDto> owners;

		private int currentPage;

		private int totalPages;

		private long totalItems;

		public OwnerSearchResponse() {
		}

		public OwnerSearchResponse(List<OwnerDto> owners, int currentPage, int totalPages, long totalItems) {
			this.owners = owners;
			this.currentPage = currentPage;
			this.totalPages = totalPages;
			this.totalItems = totalItems;
		}

		public List<OwnerDto> getOwners() {
			return owners;
		}

		public void setOwners(List<OwnerDto> owners) {
			this.owners = owners;
		}

		public int getCurrentPage() {
			return currentPage;
		}

		public void setCurrentPage(int currentPage) {
			this.currentPage = currentPage;
		}

		public int getTotalPages() {
			return totalPages;
		}

		public void setTotalPages(int totalPages) {
			this.totalPages = totalPages;
		}

		public long getTotalItems() {
			return totalItems;
		}

		public void setTotalItems(long totalItems) {
			this.totalItems = totalItems;
		}

	}

}
