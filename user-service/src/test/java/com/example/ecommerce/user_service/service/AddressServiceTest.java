package com.example.ecommerce.user_service.service;

import com.example.ecommerce.user_service.dto.AddressRequest;
import com.example.ecommerce.user_service.dto.AddressResponse;
import com.example.ecommerce.user_service.dto.LoginRequest;
import com.example.ecommerce.user_service.entity.Address;
import com.example.ecommerce.user_service.exception.AddressNotFoundException;
import com.example.ecommerce.user_service.exception.InvalidCredentialsException;
import com.example.ecommerce.user_service.repository.AddressRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AddressServiceTest {

    @Mock
    private AddressRepository addressRepository;

    @InjectMocks
    private AddressService addressService;
//    public List<AddressResponse> getAddresses(Long userId) {
//        return addressRepository.findByUserId(userId)
//                .stream()
//                .map(this::toResponse)
//                .toList();
//    }
    @Test
    void getAddresses_shouldReturnUserAddresses(){
        Long userId = 7L;

        Address address = new Address();
        address.setId(1L);
        address.setUserId(userId);
        address.setFullName("John Doe");
        address.setPhone("9876543210");
        address.setLine1("Main Street");
        address.setLine2("Apartment 2A");
        address.setCity("Delhi");
        address.setState("Delhi");
        address.setPostalCode("110001");
        address.setCountry("India");
        address.setDefaultAddress(true);

        when(addressRepository.findByUserId(userId))
                .thenReturn(List.of(address));

        List<AddressResponse> responses =
                addressService.getAddresses(userId);

        assertEquals(1, responses.size());

        AddressResponse response = responses.get(0);

        assertEquals(1L, response.id());
        assertEquals("John Doe", response.fullName());
        assertEquals("9876543210", response.phone());
        assertEquals("Main Street", response.line1());
        assertEquals("Apartment 2A", response.line2());
        assertEquals("Delhi", response.city());
        assertEquals("Delhi", response.state());
        assertEquals("110001", response.postalCode());
        assertEquals("India", response.country());
        assertTrue(response.defaultAddress());

        verify(addressRepository).findByUserId(userId);

    }

    @Test
    void getAddresses_shouldReturnEmptyList_whenUserHasNoAddresses(){
        Long userId = 7L;
        when(addressRepository.findByUserId(userId))
                .thenReturn(List.of());

        List<AddressResponse> responses =
                addressService.getAddresses(userId);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());

        verify(addressRepository).findByUserId(userId);


    }
    @Test
    void getAddress_shouldReturnAddress_whenAddressBelongsToUser(){
        Long addressId =1L;
        Long userId = 7L;

        Address address = new Address();
        address.setId(1L);
        address.setUserId(userId);
        address.setFullName("John Doe");
        address.setPhone("9876543210");
        address.setLine1("Main Street");
        address.setLine2("Apartment 2A");
        address.setCity("Delhi");
        address.setState("Delhi");
        address.setPostalCode("110001");
        address.setCountry("India");
        address.setDefaultAddress(true);

        when(addressRepository.findByIdAndUserId(addressId,userId))
                .thenReturn(Optional.of(address));

        AddressResponse response =
                addressService.getAddress(userId, addressId);

        assertEquals(addressId, response.id());
        assertEquals("John Doe", response.fullName());
        assertEquals("9876543210", response.phone());
        assertEquals("Main Street", response.line1());
        assertEquals("Apartment 2A", response.line2());
        assertEquals("Delhi", response.city());
        assertEquals("Delhi", response.state());
        assertEquals("110001", response.postalCode());
        assertEquals("India", response.country());
        assertTrue(response.defaultAddress());

        verify(addressRepository).findByIdAndUserId(addressId, userId);
    }
    @Test
    void getAddress_shouldThrowException_whenAddressDoesNotBelongToUser(){
        Long addressId =1L;
        Long userId = 7L;
        when(addressRepository.findByIdAndUserId(addressId, userId))
                .thenReturn(Optional.empty());

        assertThrows(
                AddressNotFoundException.class,
                () -> addressService.getAddress(userId, addressId)
        );


        verify(addressRepository).findByIdAndUserId(addressId, userId);
    }
//    toResponse(addressRepository.save(address));
    @Test
    void createAddress_shouldSaveAddressForUser(){
        Long userId = 7L;

        AddressRequest request = new AddressRequest(
                "John Doe",
                "9876543210",
                "Main Street",
                "Apartment 2A",
                "Delhi",
                "Delhi",
                "110001",
                "India",
                true
        );

        Address savedAddress = new Address();
        savedAddress.setId(1L);
        savedAddress.setUserId(userId);
        savedAddress.setFullName("John Doe");
        savedAddress.setPhone("9876543210");
        savedAddress.setLine1("Main Street");
        savedAddress.setLine2("Apartment 2A");
        savedAddress.setCity("Delhi");
        savedAddress.setState("Delhi");
        savedAddress.setPostalCode("110001");
        savedAddress.setCountry("India");
        savedAddress.setDefaultAddress(true);

        when(addressRepository.save(any(Address.class)))
                .thenReturn(savedAddress);

        AddressResponse response =
                addressService.createAddress(userId, request);

        assertEquals(1L, response.id());
        assertEquals("John Doe", response.fullName());
        assertEquals("9876543210", response.phone());
        assertEquals("Main Street", response.line1());
        assertEquals("Apartment 2A", response.line2());
        assertEquals("Delhi", response.city());
        assertEquals("Delhi", response.state());
        assertEquals("110001", response.postalCode());
        assertEquals("India", response.country());
        assertTrue(response.defaultAddress());

        verify(addressRepository).save(any(Address.class));

    }
    @Test
    void updateAddress_shouldUpdateAddress_whenAddressBelongsToUser(){
        Long userId=1L;
        Long addressId=7L;
        AddressRequest request = new AddressRequest(
                "John Doe",
                "9876543210",
                "Main Street",
                "Apartment 2A",
                "Delhi",
                "Delhi",
                "110001",
                "India",
                true
        );
        Address address = new Address();
        address.setId(addressId);
        address.setUserId(userId);

        when(addressRepository.findByIdAndUserId(addressId, userId))
                .thenReturn(Optional.of(address));

        when(addressRepository.save(address))
                .thenReturn(address);

        AddressResponse response =
                addressService.updateAddress(userId, addressId, request);

        assertEquals(addressId, response.id());
        assertEquals("John Doe", response.fullName());
        assertEquals("9876543210", response.phone());
        assertEquals("Main Street", response.line1());
        assertEquals("Apartment 2A", response.line2());
        assertEquals("Delhi", response.city());
        assertEquals("Delhi", response.state());
        assertEquals("110001", response.postalCode());
        assertEquals("India", response.country());
        assertTrue(response.defaultAddress());

        verify(addressRepository).findByIdAndUserId(addressId, userId);

        verify(addressRepository).save(address);

    }
    @Test
    void updateAddress_shouldThrowException_whenAddressDoesNotBelongToUser(){
        Long addressId =1L;
        Long userId = 7L;

        AddressRequest request = new AddressRequest(
                "John Doe",
                "9876543210",
                "Main Street",
                "Apartment 2A",
                "Delhi",
                "Delhi",
                "110001",
                "India",
                true
        );
        when(addressRepository.findByIdAndUserId(addressId, userId))
                .thenReturn(Optional.empty());

        assertThrows(
                AddressNotFoundException.class,
                () -> addressService.updateAddress(userId, addressId,request)
        );


        verify(addressRepository).findByIdAndUserId(addressId, userId);
        verify(addressRepository, never()).save(any(Address.class));
    }

    @Test
    void deleteAddress_shouldDeleteAddress_whenAddressBelongsToUser(){
        Long userId=1L;
        Long addressId=7L;

        Address address = new Address();
        address.setId(addressId);
        address.setUserId(userId);
        when(addressRepository.findByIdAndUserId(addressId, userId))
                .thenReturn(Optional.of(address));

        addressService.deleteAddress(userId, addressId);

        verify(addressRepository)
                .findByIdAndUserId(addressId, userId);

        verify(addressRepository).delete(address);


    }
    @Test
    void deleteAddress_shouldThrowException_whenAddressDoesNotBelongToUser(){
        Long userId = 1L;
        Long addressId = 7L;
        when(addressRepository.findByIdAndUserId(addressId, userId))
                .thenReturn(Optional.empty());

        assertThrows(
                AddressNotFoundException.class,
                () -> addressService.deleteAddress(userId, addressId)
        );

        verify(addressRepository)
                .findByIdAndUserId(addressId, userId);

        verify(addressRepository, never()).delete(any(Address.class));
    }

}
