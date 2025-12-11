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

import java.util.Base64;

/**
 * Data Transfer Object for Owner that masks the internal database ID.
 *
 * @author Devin AI
 */
public class OwnerDto {

	private String publicId;

	private String firstName;

	private String lastName;

	private String address;

	private String city;

	private String telephone;

	public OwnerDto() {
	}

	public OwnerDto(Owner owner) {
		this.publicId = encodeId(owner.getId());
		this.firstName = owner.getFirstName();
		this.lastName = owner.getLastName();
		this.address = owner.getAddress();
		this.city = owner.getCity();
		this.telephone = owner.getTelephone();
	}

	private static String encodeId(Integer id) {
		if (id == null) {
			return null;
		}
		return Base64.getUrlEncoder().withoutPadding().encodeToString(("owner-" + id).getBytes());
	}

	public static Integer decodeId(String publicId) {
		if (publicId == null || publicId.isEmpty()) {
			return null;
		}
		try {
			String decoded = new String(Base64.getUrlDecoder().decode(publicId));
			if (decoded.startsWith("owner-")) {
				return Integer.parseInt(decoded.substring(6));
			}
		}
		catch (IllegalArgumentException e) {
			return null;
		}
		return null;
	}

	public String getPublicId() {
		return publicId;
	}

	public void setPublicId(String publicId) {
		this.publicId = publicId;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getTelephone() {
		return telephone;
	}

	public void setTelephone(String telephone) {
		this.telephone = telephone;
	}

}
