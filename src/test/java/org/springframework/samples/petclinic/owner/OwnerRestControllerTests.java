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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test class for {@link OwnerRestController}
 *
 * @author Devin AI
 */
@WebMvcTest(OwnerRestController.class)
@DisabledInNativeImage
@DisabledInAotMode
class OwnerRestControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private OwnerRepository owners;

	private Owner george;

	private Owner betty;

	@BeforeEach
	void setup() {
		george = new Owner();
		george.setId(1);
		george.setFirstName("George");
		george.setLastName("Franklin");
		george.setAddress("110 W. Liberty St.");
		george.setCity("Madison");
		george.setTelephone("6085551023");

		betty = new Owner();
		betty.setId(2);
		betty.setFirstName("Betty");
		betty.setLastName("Davis");
		betty.setAddress("638 Cardinal Ave.");
		betty.setCity("Sun Prairie");
		betty.setTelephone("6085551749");
	}

	@Test
	void testSearchOwnersReturnsJsonList() throws Exception {
		Page<Owner> ownersPage = new PageImpl<>(List.of(george, betty));
		given(this.owners.findByLastNameStartingWith(eq(""), any(Pageable.class))).willReturn(ownersPage);

		mockMvc.perform(get("/api/owners").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.owners", hasSize(2)))
			.andExpect(jsonPath("$.owners[0].firstName", is("George")))
			.andExpect(jsonPath("$.owners[0].lastName", is("Franklin")))
			.andExpect(jsonPath("$.owners[0].address", is("110 W. Liberty St.")))
			.andExpect(jsonPath("$.owners[0].city", is("Madison")))
			.andExpect(jsonPath("$.owners[0].telephone", is("6085551023")))
			.andExpect(jsonPath("$.owners[1].firstName", is("Betty")))
			.andExpect(jsonPath("$.owners[1].lastName", is("Davis")))
			.andExpect(jsonPath("$.currentPage", is(1)))
			.andExpect(jsonPath("$.totalPages", is(1)))
			.andExpect(jsonPath("$.totalItems", is(2)));
	}

	@Test
	void testSearchOwnersByLastName() throws Exception {
		Page<Owner> ownersPage = new PageImpl<>(List.of(george));
		given(this.owners.findByLastNameStartingWith(eq("Franklin"), any(Pageable.class))).willReturn(ownersPage);

		mockMvc.perform(get("/api/owners").param("lastName", "Franklin").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.owners", hasSize(1)))
			.andExpect(jsonPath("$.owners[0].firstName", is("George")))
			.andExpect(jsonPath("$.owners[0].lastName", is("Franklin")));
	}

	@Test
	void testSearchOwnersEmptyResult() throws Exception {
		Page<Owner> emptyPage = new PageImpl<>(List.of());
		given(this.owners.findByLastNameStartingWith(eq("Unknown"), any(Pageable.class))).willReturn(emptyPage);

		mockMvc.perform(get("/api/owners").param("lastName", "Unknown").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.owners", hasSize(0)))
			.andExpect(jsonPath("$.totalItems", is(0)))
			.andExpect(jsonPath("$.totalPages", is(1)));
	}

	@Test
	void testSearchOwnersWithPagination() throws Exception {
		Page<Owner> ownersPage = new PageImpl<>(List.of(george), org.springframework.data.domain.PageRequest.of(1, 5),
				10);
		given(this.owners.findByLastNameStartingWith(eq(""), any(Pageable.class))).willReturn(ownersPage);

		mockMvc.perform(get("/api/owners").param("page", "2").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.owners", hasSize(1)))
			.andExpect(jsonPath("$.currentPage", is(2)))
			.andExpect(jsonPath("$.totalPages", is(2)))
			.andExpect(jsonPath("$.totalItems", is(10)));
	}

	@Test
	void testOwnerDtoMasksInternalId() throws Exception {
		Page<Owner> ownersPage = new PageImpl<>(List.of(george));
		given(this.owners.findByLastNameStartingWith(eq(""), any(Pageable.class))).willReturn(ownersPage);

		mockMvc.perform(get("/api/owners").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.owners[0].publicId").exists())
			.andExpect(jsonPath("$.owners[0].id").doesNotExist());
	}

}
