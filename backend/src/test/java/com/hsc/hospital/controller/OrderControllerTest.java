package com.hsc.hospital.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hsc.hospital.entity.dto.request.UpdateOrderRequest;
import com.hsc.hospital.entity.vo.OrderArrangeVo;
import com.hsc.hospital.entity.vo.OrderVo;
import com.hsc.hospital.entity.vo.OrdersPageVo;
import com.hsc.hospital.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class OrderControllerTest {

    private MockMvc mockMvc;

    @Mock
    private OrderService orderService;

    @InjectMocks
    private OrderController orderController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(orderController).build();
    }

    @Test
    public void testUpdateOrder() throws Exception {
        UpdateOrderRequest req = new UpdateOrderRequest();
        when(orderService.updateOrder(any(UpdateOrderRequest.class))).thenReturn(true);

        mockMvc.perform(post("/order/updateOrder")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testUpdatePrice() throws Exception {
        when(orderService.updatePrice(1)).thenReturn(true);

        mockMvc.perform(get("/order/updatePrice")
                .param("oId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testFindOrderFinish() throws Exception {
        when(orderService.findOrderFinish(1, 10, "", 1)).thenReturn(new OrdersPageVo());

        mockMvc.perform(get("/order/findOrderFinish")
                .param("pageNumber", "1")
                .param("size", "10")
                .param("query", "")
                .param("dId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testFindOrderByDid() throws Exception {
        when(orderService.findOrderByDid(1, 10, "", 1)).thenReturn(new OrdersPageVo());

        mockMvc.perform(get("/order/findOrderByDid")
                .param("pageNumber", "1")
                .param("size", "10")
                .param("query", "")
                .param("dId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testCountOrderPeople() throws Exception {
        when(orderService.countOrderPeople(anyString())).thenReturn(5);

        mockMvc.perform(get("/order/orderPeople"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testCountOrderPeopleByDid() throws Exception {
        when(orderService.countOrderPeopleByDid(anyString(), anyInt())).thenReturn(5);

        mockMvc.perform(get("/order/orderPeopleByDid")
                .param("dId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testCountOrderGender() throws Exception {
        when(orderService.countOrderGender()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/order/orderGender"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testUpdateOrderByAdd() throws Exception {
        UpdateOrderRequest req = new UpdateOrderRequest();
        when(orderService.updateOrderByAdd(any(UpdateOrderRequest.class))).thenReturn(true);

        mockMvc.perform(post("/order/updateOrderByAdd")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testFindTotalPrice() throws Exception {
        when(orderService.findTotalPrice(1)).thenReturn(true);

        mockMvc.perform(get("/order/findTotalPrice")
                .param("oId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testFindOrderTime() throws Exception {
        when(orderService.findOrderTime("1")).thenReturn(new OrderArrangeVo());

        mockMvc.perform(get("/order/findOrderTime")
                .param("arId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testCountOrderSection() throws Exception {
        when(orderService.countOrderSection()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/order/orderSection"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }
}
