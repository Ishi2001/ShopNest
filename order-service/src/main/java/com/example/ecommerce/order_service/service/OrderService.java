package com.example.ecommerce.order_service.service;

import com.example.ecommerce.order_service.clients.InventoryOpenFeignClient;
import com.example.ecommerce.order_service.clients.UserOpenFeignClient;
import com.example.ecommerce.order_service.dto.OrderRequestDto;
import com.example.ecommerce.order_service.entity.OrderItem;
import com.example.ecommerce.order_service.entity.OrderStatus;
import com.example.ecommerce.order_service.entity.Orders;
import com.example.ecommerce.order_service.exception.InvalidOrderStateException;
import com.example.ecommerce.order_service.exception.OrderNotFoundException;
import com.example.ecommerce.order_service.repository.OrdersRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrdersRepository orderRepository;
    private final ModelMapper modelMapper;
    private final InventoryOpenFeignClient inventoryOpenFeignClient;
    private final UserOpenFeignClient userOpenFeignClient;


    public List<OrderRequestDto> getAllOrders() {
        log.info("Fetching all inventory items");
        List<Orders> inventories = orderRepository.findAll();
        return inventories.stream()
                .map(product -> modelMapper.map(product, OrderRequestDto.class))
                .toList();
    }

    public OrderRequestDto getOrderById(Long userId, Long orderId) {
        Orders order = orderRepository
                .findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException(
                        "Order not found with id: " + orderId
                ));

        return modelMapper.map(order, OrderRequestDto.class);
    }
//    public OrderRequestDto getOrderById(Long id) {
//        log.info("Fetching Order with ID: {}", id);
//       Orders order = orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Order not found"));
//        return modelMapper.map( order, OrderRequestDto.class);
//    }

    //    @Retry(name="inventoryRetry", fallbackMethod = "createOrderFallback")
//    @RateLimiter(name="inventoryRateLimiter",fallbackMethod = "createOrderFallback")
//    @CircuitBreaker(name="inventoryCircuitBreaker",fallbackMethod = "createOrderFallback")
//    public OrderRequestDto createOrder(OrderRequestDto orderRequestDto) {
//        log.info("Calling the createOrder method");
//        Double totalPrice=inventoryOpenFeignClient.reduceStocks(orderRequestDto);
//
//        Orders orders=modelMapper.map(orderRequestDto,Orders.class);
//        for(OrderItem orderItem:orders.getItems()){
//            orderItem.setOrders(orders);
//        }
//        orders.setTotalPrice(totalPrice);
//        orders.setOrderStatus(OrderStatus.CONFIRMED);
//
//        Orders savedOrder=orderRepository.save(orders);
//        return modelMapper.map(savedOrder,OrderRequestDto.class);
//    }
    public OrderRequestDto createOrder(
            Long userId,
            OrderRequestDto orderRequestDto) {

        userOpenFeignClient.getAddress(
                userId,
                orderRequestDto.getAddressId()
        );

        Double totalPrice =
                inventoryOpenFeignClient.reduceStocks(orderRequestDto);

        Orders order = modelMapper.map(orderRequestDto, Orders.class);

        order.setUserId(userId);
        order.setAddressId(orderRequestDto.getAddressId());
        order.setTotalPrice(totalPrice);
        order.setOrderStatus(OrderStatus.PENDING);

        for (OrderItem item : order.getItems()) {
            item.setOrders(order);
        }

        Orders savedOrder = orderRepository.save(order);

        return modelMapper.map(savedOrder, OrderRequestDto.class);
    }

    public List<OrderRequestDto> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId)
                .stream()
                .map(order -> modelMapper.map(order, OrderRequestDto.class))
                .toList();
    }

    public OrderRequestDto createOrderFallback(OrderRequestDto orderRequestDto, Throwable throwable) {
        log.error("Fallback Occurred due to : {}", throwable.getMessage());

        return new OrderRequestDto();

    }

    public void updateStatus(Long userId, Long orderId, OrderStatus status) {
        Orders order = orderRepository
                .findByIdAndUserId(orderId, userId)
                .orElseThrow(() ->
                        new OrderNotFoundException("Order not found"));

        if (order.getOrderStatus() != OrderStatus.PENDING) {
            throw new InvalidOrderStateException(
                    "Only pending orders can change status"
            );
        }

        if (status != OrderStatus.CONFIRMED &&
                status != OrderStatus.CANCELLED) {
            throw new InvalidOrderStateException(
                    "Invalid order status"
            );
        }

        order.setOrderStatus(status);
        orderRepository.save(order);

    }


}
