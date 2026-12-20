package com.example.ecommerce.order_service.service;

import com.example.ecommerce.order_service.clients.InventoryOpenFeignClient;
import com.example.ecommerce.order_service.clients.UserOpenFeignClient;
import com.example.ecommerce.order_service.dto.AddressResponse;
import com.example.ecommerce.order_service.dto.OrderRequestDto;
import com.example.ecommerce.order_service.entity.OrderStatus;
import com.example.ecommerce.order_service.entity.Orders;
import com.example.ecommerce.order_service.exception.InvalidOrderStateException;
import com.example.ecommerce.order_service.exception.OrderNotFoundException;
import com.example.ecommerce.order_service.repository.OrdersRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {
    @Mock
    private OrdersRepository ordersRepository;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private InventoryOpenFeignClient inventoryOpenFeignClient;

    @Mock
    private UserOpenFeignClient userOpenFeignClient;

    @InjectMocks
    private OrderService orderService;

    private Orders createOrder(
            Long id,
            Long userId,
            Long addressId,
            Double totalPrice,
            OrderStatus status) {

        Orders order = new Orders();
        order.setId(id);
        order.setUserId(userId);
        order.setAddressId(addressId);
        order.setTotalPrice(totalPrice);
        order.setOrderStatus(status);

        return order;
    }

    private OrderRequestDto createOrderDto(
            Long id,
            Long userId,
            Long addressId,
            double totalPrice,
            OrderStatus status) {

        OrderRequestDto dto = new OrderRequestDto();
        dto.setId(id);
        dto.setUserId(userId);
        dto.setAddressId(addressId);
        dto.setTotalPrice(BigDecimal.valueOf(totalPrice));
        dto.setOrderStatus(status);

        return dto;
    }
    private AddressResponse validAddressResponse() {
        return new AddressResponse(
                10L,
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
    }


    @Test
    void getAllOrders_shouldReturnAllOrders(){
        Orders order1 = createOrder(
                1L, 7L, 10L, 200.0, OrderStatus.PENDING
        );
        Orders order2 = createOrder(
                2L, 8L, 11L, 500.0, OrderStatus.CONFIRMED
        );

        OrderRequestDto dto1 = createOrderDto(
                1L, 7L, 10L, 200.0, OrderStatus.PENDING
        );

        OrderRequestDto dto2 = createOrderDto(
                2L, 8L, 11L, 500.0, OrderStatus.CONFIRMED
        );

        when(ordersRepository.findAll())
                .thenReturn(List.of(order1, order2));

        when(modelMapper.map(order1, OrderRequestDto.class))
                .thenReturn(dto1);

        when(modelMapper.map(order2, OrderRequestDto.class))
                .thenReturn(dto2);

        List<OrderRequestDto> actualOrders =
                orderService.getAllOrders();

        assertEquals(2, actualOrders.size());
        assertEquals(dto1, actualOrders.get(0));
        assertEquals(dto2, actualOrders.get(1));

        verify(ordersRepository).findAll();
        verify(modelMapper).map(order1, OrderRequestDto.class);
        verify(modelMapper).map(order2, OrderRequestDto.class);

    }

    @Test
    void getOrderById_shouldReturnOrder_whenOrderBelongsToUser(){
        Long userId = 7L;
        Long orderId =1L;

        Orders order = createOrder(
                1L, 7L, 10L, 200.0, OrderStatus.PENDING
        );
        OrderRequestDto dto = createOrderDto(
                1L, 7L, 10L, 200.0, OrderStatus.PENDING
        );


        when(ordersRepository.findByIdAndUserId(orderId,userId))
                .thenReturn(Optional.of(order));

        when(modelMapper.map(order, OrderRequestDto.class))
                .thenReturn(dto);

        OrderRequestDto  response =
                orderService.getOrderById(userId, orderId);

        assertEquals(orderId, response.getId());
        assertEquals(userId, response.getUserId());
        assertEquals(10L, response.getAddressId());
        assertEquals(OrderStatus.PENDING, response.getOrderStatus());

        verify(ordersRepository).findByIdAndUserId(orderId,userId);
        verify(modelMapper)
                .map(order, OrderRequestDto.class);
    }
    @Test
    void getOrderById_shouldThrowException_whenOrderDoesNotExist(){
        Long userId = 7L;
        Long orderId =1L;
        when(ordersRepository.findByIdAndUserId(orderId, userId))
                .thenReturn(Optional.empty());

        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.getOrderById(userId, orderId)
        );


        verify(ordersRepository).findByIdAndUserId(orderId, userId);
    }

    @Test
    void createOrder_shouldCreatePendingOrder_whenRequestIsValid(){
        Long userId = 7L;
        Long addressId = 10L;

        OrderRequestDto request = createOrderDto(
                1L,
                userId,
                addressId,
                200.0,
                OrderStatus.PENDING
        );

        Orders order = createOrder(
                1L,
                userId,
                addressId,
                200.0,
                OrderStatus.PENDING
        );

        order.setItems(new ArrayList<>());

        AddressResponse addressResponse = new AddressResponse(
                addressId,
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

        when(userOpenFeignClient.getAddress(userId, addressId))
                .thenReturn(addressResponse);

        when(inventoryOpenFeignClient.reduceStocks(request))
                .thenReturn(200.0);

        when(modelMapper.map(request, Orders.class))
                .thenReturn(order);

        when(ordersRepository.save(order))
                .thenReturn(order);

        when(modelMapper.map(order, OrderRequestDto.class))
                .thenReturn(request);

        OrderRequestDto response =
                orderService.createOrder(userId, request);

        assertEquals(userId, response.getUserId());
        assertEquals(addressId, response.getAddressId());
        assertEquals(OrderStatus.PENDING, response.getOrderStatus());

        verify(userOpenFeignClient)
                .getAddress(userId, addressId);

        verify(inventoryOpenFeignClient)
                .reduceStocks(request);

        verify(ordersRepository)
                .save(order);

        verify(modelMapper)
                .map(order, OrderRequestDto.class);
    }
    @Test
    void createOrder_shouldFail_whenAddressIsInvalid(){
        Long userId = 7L;
        Long addressId = 10L;

        OrderRequestDto request = createOrderDto(
                1L,
                userId,
                addressId,
                200.0,
                OrderStatus.PENDING
        );

        when(userOpenFeignClient.getAddress(userId, addressId))
                .thenThrow(new RuntimeException("Address not found"));

        assertThrows(
                RuntimeException.class,
                () -> orderService.createOrder(userId, request)
        );

        verify(userOpenFeignClient)
                .getAddress(userId, addressId);

        verify(inventoryOpenFeignClient, never())
                .reduceStocks(any(OrderRequestDto.class));

        verify(ordersRepository, never())
                .save(any(Orders.class));
    }
    @Test
    void createOrder_shouldFail_whenInventoryReductionFails(){
        Long userId = 7L;
        Long addressId = 10L;

        OrderRequestDto request = createOrderDto(
                1L,
                userId,
                addressId,
                200.0,
                OrderStatus.PENDING
        );

        when(userOpenFeignClient.getAddress(userId, addressId))
                .thenReturn(validAddressResponse());

        when(inventoryOpenFeignClient.reduceStocks(request))
                .thenThrow(new RuntimeException("Insufficient stock"));

        assertThrows(
                RuntimeException.class,
                () -> orderService.createOrder(userId, request)
        );

        verify(userOpenFeignClient)
                .getAddress(userId, addressId);

        verify(inventoryOpenFeignClient)
                .reduceStocks(request);

        verify(ordersRepository, never())
                .save(any(Orders.class));
    }

    @Test
    void getOrdersByUserId_shouldReturnUserOrders(){
        Long userId = 7L;
        Long addressId = 10L;

        OrderRequestDto request = createOrderDto(
                1L,
                userId,
                addressId,
                200.0,
                OrderStatus.PENDING
        );

        Orders order = createOrder(
                1L,
                userId,
                addressId,
                200.0,
                OrderStatus.PENDING
        );
        when(ordersRepository.findByUserId(userId))
                .thenReturn(List.of(order));

        when(modelMapper.map(order, OrderRequestDto.class))
                .thenReturn(request);

        List<OrderRequestDto> response =
                orderService.getOrdersByUserId(userId);
        assertEquals(1, response.size());

        OrderRequestDto actualOrder = response.get(0);

        assertEquals(userId, actualOrder.getUserId());
        assertEquals(addressId, actualOrder.getAddressId());
        assertEquals(OrderStatus.PENDING, actualOrder.getOrderStatus());

        verify(ordersRepository)
                .findByUserId(userId);

        verify(modelMapper)
                .map(order, OrderRequestDto.class);
    }
    @Test
    void getOrdersByUserId_shouldReturnEmptyList_whenUserHasNoOrders(){
        Long userId = 7L;

        when(ordersRepository.findByUserId(userId))
                .thenReturn(List.of());

        List<OrderRequestDto> response =
                orderService.getOrdersByUserId(userId);

        assertNotNull(response);
        assertTrue(response.isEmpty());

        verify(ordersRepository)
                .findByUserId(userId);

        verifyNoInteractions(modelMapper);
    }


    @Test
    void updateStatus_shouldConfirmOrder_whenStatusIsConfirmed(){
        Long userId = 7L;
        Long orderId = 10L;
        Long addressId = 20L;

        Orders order = createOrder(
                orderId,
                userId,
                addressId,
                200.0,
                OrderStatus.PENDING
        );

        when(ordersRepository.findByIdAndUserId(orderId, userId))
                .thenReturn(Optional.of(order));

        orderService.updateStatus(
                userId,
                orderId,
                OrderStatus.CONFIRMED
        );

        assertEquals(
                OrderStatus.CONFIRMED,
                order.getOrderStatus()
        );

        verify(ordersRepository)
                .findByIdAndUserId(orderId, userId);

        verify(ordersRepository).save(order);

    }
    @Test
    void updateStatus_shouldCancelOrder_whenStatusIsCancelled(){
        Long userId = 7L;
        Long orderId = 10L;
        Long addressId = 20L;

        Orders order = createOrder(
                orderId,
                userId,
                addressId,
                200.0,
                OrderStatus.PENDING
        );

        when(ordersRepository.findByIdAndUserId(orderId, userId))
                .thenReturn(Optional.of(order));

        orderService.updateStatus(
                userId,
                orderId,
                OrderStatus.CANCELLED
        );

        assertEquals(
                OrderStatus.CANCELLED,
                order.getOrderStatus()
        );

        verify(ordersRepository)
                .findByIdAndUserId(orderId, userId);

        verify(ordersRepository).save(order);
    }
    @Test
    void updateStatus_shouldThrowException_whenOrderDoesNotExist(){
        Long userId = 7L;
        Long orderId = 10L;

        when(ordersRepository.findByIdAndUserId(orderId, userId))
                .thenReturn(Optional.empty());

        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.updateStatus(
                        userId,
                        orderId,
                        OrderStatus.CONFIRMED
                )
        );

        verify(ordersRepository)
                .findByIdAndUserId(orderId, userId);

        verify(ordersRepository, never())
                .save(any(Orders.class));
    }
    @Test
    void updateStatus_shouldThrowException_whenOrderIsNotPending(){
            Long userId = 7L;
            Long orderId = 10L;
            Long addressId = 20L;

            Orders order = createOrder(
                    orderId,
                    userId,
                    addressId,
                    200.0,
                    OrderStatus.CONFIRMED
            );

            when(ordersRepository.findByIdAndUserId(orderId, userId))
                    .thenReturn(Optional.of(order));

            assertThrows(
                    InvalidOrderStateException.class,
                    () -> orderService.updateStatus(userId, orderId,OrderStatus.CANCELLED)
            );

            verify(ordersRepository)
                    .findByIdAndUserId(orderId, userId);

            verify(ordersRepository, never()).save(any(Orders.class));

    }
    @Test
    void updateStatus_shouldThrowException_whenStatusIsInvalid(){
        Long userId = 7L;
        Long orderId = 10L;
        Long addressId = 20L;

        Orders order = createOrder(
                orderId,
                userId,
                addressId,
                200.0,
                OrderStatus.PENDING
        );

        when(ordersRepository.findByIdAndUserId(orderId, userId))
                .thenReturn(Optional.of(order));

        assertThrows(
                InvalidOrderStateException.class,
                () -> orderService.updateStatus(
                        userId,
                        orderId,
                        OrderStatus.DELIVERED
                )
        );

        verify(ordersRepository)
                .findByIdAndUserId(orderId, userId);

        verify(ordersRepository, never()).save(any(Orders.class));


    }

}
