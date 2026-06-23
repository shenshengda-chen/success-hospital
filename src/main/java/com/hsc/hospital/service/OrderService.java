package com.hsc.hospital.service;

import com.hsc.hospital.entity.dto.request.AddOrderRequest;
import com.hsc.hospital.entity.dto.request.UpdateOrderRequest;
import com.hsc.hospital.entity.po.Orders;
import com.hsc.hospital.entity.vo.OrderArrangeVo;
import com.hsc.hospital.entity.vo.OrderVo;
import com.hsc.hospital.entity.vo.OrdersPageVo;

import java.util.List;

public interface OrderService {
    OrdersPageVo findOrdersPages(Integer pageNum, Integer pageSize, String query);
    Boolean deleteOrder(Integer oId);
    void addOrder(AddOrderRequest request, String arId);
    List<OrderVo> findOrderByPid(Integer pId);
    Orders findOrderByOid(Integer oId);
    List<OrderVo> findOrderByNull(Integer dId, String oStart);
    Boolean updateOrder(UpdateOrderRequest request);
    Boolean updatePrice(Integer oId);
    OrdersPageVo findOrderFinish(Integer pageNum, Integer pageSize, String pid, Integer dId);
    OrdersPageVo findOrderByDid(Integer pageNum, Integer pageSize, String pId, Integer dId);
    Integer countOrderPeople(String oStart);
    Integer countOrderPeopleByDid(String oStart, Integer dId);
    List<String> countOrderGender();
    Boolean updateOrderByAdd(UpdateOrderRequest request);
    Boolean findTotalPrice(int oId);
    OrderArrangeVo findOrderTime(String arId);
    List<String> countOrderSection();
}
