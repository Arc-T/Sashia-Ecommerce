package com.sashia.ecommerce.identity.address;

import com.sashia.ecommerce.identity.address.dto.AddressCreateRequest;
import com.sashia.ecommerce.identity.address.dto.AddressUpdateRequest;
import com.sashia.shared.BaseControllerTest;
import com.sashia.shared.WithDefaultUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Address Controller Tests")
class AddressControllerTest extends BaseControllerTest {

    private static final String BASE_URL = "/addresses";

    @Nested
    @DisplayName("CRUD & Ownership " + BASE_URL)
    class AddressCrud {

        @Test
        @WithDefaultUser
        @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
        @DisplayName("Should create, list, read, update, and soft-delete current user's address")
        void shouldCrudAddress() throws Exception {
            var createReq = new AddressCreateRequest(
                    "HOME",
                    1L,
                    "Valiasr St, No 10",
                    "1234567890",
                    "35.6892",
                    "51.3890",
                    "Main home"
            );

            String location = mockMvc().perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(createReq)))
                    .andExpect(status().isCreated())
                    .andReturn().getResponse().getHeader("Location");

            mockMvc().perform(get(BASE_URL + "/me"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].addressLine").value("Valiasr St, No 10"));

            mockMvc().perform(get(location))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.postalCode").value("1234567890"));

            var updateReq = new AddressUpdateRequest(
                    "WORK",
                    1L,
                    "Azadi Ave, No 42",
                    "0987654321",
                    null,
                    null,
                    "Office"
            );

            mockMvc().perform(put(location)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(updateReq)))
                    .andExpect(status().isNoContent());

            mockMvc().perform(get(location))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.addressType").value("WORK"))
                    .andExpect(jsonPath("$.addressLine").value("Azadi Ave, No 42"));

            mockMvc().perform(delete(location))
                    .andExpect(status().isNoContent());

            mockMvc().perform(get(location))
                    .andExpect(status().isNotFound());
        }

        @Test
        @WithDefaultUser(userId = 999L)
        @DisplayName("Should return 403 when reading another user's address")
        void shouldForbidAccessingOtherUsersAddress() throws Exception {
            mockMvc().perform(get(BASE_URL + "/1"))
                    .andExpect(status().isForbidden());
        }

    }

}
