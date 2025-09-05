package com.example.kira.orderservice.service.Impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.kira.orderservice.advice.exception.DataNotFound;
import com.example.kira.orderservice.advice.exception.PaymentException;
import com.example.kira.orderservice.data.dao.OrderDAO;
import com.example.kira.orderservice.data.db.Enum.OrderStatus;
import com.example.kira.orderservice.data.db.entity.Order;
import com.example.kira.orderservice.data.db.entity.OrderItem;
import com.example.kira.orderservice.data.dto.*;
import com.example.kira.orderservice.feign.Order_PaymentFeign;
import com.example.kira.orderservice.feign.Order_ProductFeign;
import com.example.kira.orderservice.service.OrderService;
import com.example.kira.orderservice.util.LoggerUtil;
import org.apache.logging.log4j.Logger;

@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger log = LoggerUtil.getInstance().getLogger(OrderServiceImpl.class);

    @Autowired
    Order_ProductFeign productFeign;

    @Autowired
    OrderDAO orderDAO;

    @Autowired
    Order_PaymentFeign paymentFeign;

    @Override
    public OrderDisplayDTO createOrder(OrderDTO dto) {
        log.info("Creating order for customer: {}", dto.getCustomerID());

        List<OrderItemDTO> validItems = dto.getOrderItem().stream()
                .filter(item -> {
                    ProductDTO product = productFeign.productDetail(item.getProductID());
                    boolean valid = product != null && product.getQuantity() >= item.getQuantity();
                    if (!valid) log.warn("Product {} not available or insufficient quantity", item.getProductID());
                    return valid;
                })
                .collect(Collectors.toList());

        double totalAmount = validItems.stream()
                .mapToDouble(item -> item.getQuantity() * productFeign.productDetail(item.getProductID()).getUnitPrice())
                .sum();

        Order order = new Order();
        order.setCustomerId(dto.getCustomerID());
        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatus.CREATED);

        List<OrderItem> orderItems = validItems.stream()
                .map(item -> {
                    ProductDTO p = productFeign.productDetail(item.getProductID());
                    OrderItem orderItem = new OrderItem();
                    orderItem.setProductId(item.getProductID());
                    orderItem.setQuantity(item.getQuantity());
                    orderItem.setUnitPrice(p.getUnitPrice());
                    return orderItem;
                }).collect(Collectors.toList());

        order.setItems(orderItems);
        orderDAO.createOrder(order);
        log.info("Order {} created successfully with total amount {}", order.getOrderId(), totalAmount);


        List<UpdateFieldDTO> updateList= orderItems.stream()
     			                   .map(e->{
     			                	   UpdateFieldDTO df=new UpdateFieldDTO();
     			                	   df.setProductId(e.getProductId());
     			                	   df.setQuantity(e.getQuantity());
     			                	   return df;
     			                   })
     			                   .collect(Collectors.toList());


        productFeign.productUpdate(updateList);
        log.info("Updated product quantities via ProductFeign");

        OrderDisplayDTO odt = new OrderDisplayDTO();
        BeanUtils.copyProperties(order, odt);
        return odt;
    }

    @Override
    public OrderDisplayDTO getByOrderId(String orderId) {
        log.info("Fetching order by ID: {}", orderId);
        Order order = orderDAO.findById(orderId).orElseThrow(() -> new DataNotFound("Order not found"));
        OrderDisplayDTO dto = new OrderDisplayDTO();
        BeanUtils.copyProperties(order, dto);
        log.info("Order {} fetched successfully", orderId);
        return dto;
    }

    @Override
    public OrderDisplayDTO updateStatus(String orderId) {
        log.info("Updating order status for ID: {}", orderId);
        Order order = orderDAO.findById(orderId)
                .orElseThrow(() -> new DataNotFound("Incorrect orderId"));

        String paymentResult = paymentFeign.paymentFromCustomer(order.getOrderId());
        if ("Success".equalsIgnoreCase(paymentResult)) {
            Order updatedOrder = orderDAO.updateStatus(order.getOrderId());
            log.info("Payment successful. Order {} status updated to CONFIRMED", orderId);
            OrderDisplayDTO dto = new OrderDisplayDTO();
            BeanUtils.copyProperties(updatedOrder, dto);
            return dto;
        } else {
            log.error("Payment failed for order {}", orderId);
            throw new PaymentException("Payment is not in progress");
        }
    }
}
