package com.example.ecommerce.user_service.controller;

import com.example.ecommerce.user_service.dto.AddressRequest;
import com.example.ecommerce.user_service.dto.AddressResponse;
import com.example.ecommerce.user_service.exception.AddressNotFoundException;
import com.example.ecommerce.user_service.service.AddressService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = AddressController.class, properties = {
        "spring.cloud.config.enabled=false",
        "spring.cloud.config.import-check.enabled=false",
        "spring.config.import=optional:configserver:"
})
@AutoConfigureMockMvc(addFilters = false)
class AddressControllerTest {
    private static final String BASE_URL = "/users/me/addresses";

    @Autowired private MockMvc mockMvc;
    @MockBean private AddressService addressService;

    @Test
    void getAddresses_shouldReturnAddresses() throws Exception {
        Long userId = 7L;
        when(addressService.getAddresses(userId)).thenReturn(List.of(address(1L)));

        mockMvc.perform(get(BASE_URL).header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].fullName").value("John Doe"))
                .andExpect(jsonPath("$[0].city").value("Delhi"));

        verify(addressService).getAddresses(userId);
    }

    @Test
    void getAddresses_shouldReturnBadRequest_whenUserIdHeaderIsMissing() throws Exception {
        mockMvc.perform(get(BASE_URL)).andExpect(status().isBadRequest());
        verify(addressService, never()).getAddresses(any());
    }

    @Test
    void getAddress_shouldReturnAddress() throws Exception {
        Long userId = 7L;
        Long addressId = 1L;
        when(addressService.getAddress(userId, addressId)).thenReturn(address(addressId));

        mockMvc.perform(get(BASE_URL + "/" + addressId).header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fullName").value("John Doe"));

        verify(addressService).getAddress(userId, addressId);
    }

    @Test
    void getAddress_shouldReturnNotFound_whenAddressDoesNotExist() throws Exception {
        Long userId = 7L;
        Long addressId = 99L;
        when(addressService.getAddress(userId, addressId))
                .thenThrow(new AddressNotFoundException("Address not found"));

        mockMvc.perform(get(BASE_URL + "/" + addressId).header("X-User-Id", userId))
                .andExpect(status().isNotFound());
        verify(addressService).getAddress(userId, addressId);
    }

    @Test
    void createAddress_shouldReturnCreatedAddress() throws Exception {
        Long userId = 7L;
        when(addressService.createAddress(eq(userId), any(AddressRequest.class)))
                .thenReturn(address(1L));

        mockMvc.perform(post(BASE_URL).header("X-User-Id", userId)
                        .contentType(APPLICATION_JSON).content(addressJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fullName").value("John Doe"));
        verify(addressService).createAddress(eq(userId), any(AddressRequest.class));
    }

    @Test
    void updateAddress_shouldReturnUpdatedAddress() throws Exception {
        Long userId = 7L;
        Long addressId = 1L;
        when(addressService.updateAddress(eq(userId), eq(addressId), any(AddressRequest.class)))
                .thenReturn(address(addressId));

        mockMvc.perform(put(BASE_URL + "/" + addressId).header("X-User-Id", userId)
                        .contentType(APPLICATION_JSON).content(addressJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fullName").value("John Doe"));
        verify(addressService).updateAddress(eq(userId), eq(addressId), any(AddressRequest.class));
    }

    @Test
    void deleteAddress_shouldReturnNoContent() throws Exception {
        Long userId = 7L;
        Long addressId = 1L;
        doNothing().when(addressService).deleteAddress(userId, addressId);

        mockMvc.perform(delete(BASE_URL + "/" + addressId).header("X-User-Id", userId))
                .andExpect(status().isNoContent());
        verify(addressService).deleteAddress(userId, addressId);
    }

    @Test
    void deleteAddress_shouldReturnNotFound_whenAddressDoesNotExist() throws Exception {
        Long userId = 7L;
        Long addressId = 99L;
        doThrow(new AddressNotFoundException("Address not found"))
                .when(addressService).deleteAddress(userId, addressId);

        mockMvc.perform(delete(BASE_URL + "/" + addressId).header("X-User-Id", userId))
                .andExpect(status().isNotFound());
        verify(addressService).deleteAddress(userId, addressId);
    }

    private AddressResponse address(Long id) {
        return new AddressResponse(id, "John Doe", "9876543210", "Main Street",
                "Apartment 2A", "Delhi", "Delhi", "110001", "India", true);
    }

    private String addressJson() {
        return """
                {"fullName":"John Doe","phone":"9876543210","line1":"Main Street",
                 "line2":"Apartment 2A","city":"Delhi","state":"Delhi",
                 "postalCode":"110001","country":"India","defaultAddress":true}
                """;
    }
}
