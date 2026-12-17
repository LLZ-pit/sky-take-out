package com.sky.task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/*
* 定时任务类来处理订单的状态
* */
@Component
@Slf4j
public class OrderTask {
    @Autowired
    private OrderMapper orderMapper;


    //处理超时还没有付款的订单
    @Scheduled(cron="0 * * * * ?")//每分钟触发一次
    public void processTimeoutOrder(){
        log.info("定时处理超时没支付的订单:{}", LocalDateTime.now());
        LocalDateTime time = LocalDateTime.now().plusMinutes(-15);
        List<Orders> orderTimeLT = orderMapper.getBystatusAndOrderTimeLT(Orders.PENDING_PAYMENT, time);
        //遍历集合处理取消订单
        if(orderTimeLT.isEmpty()&&orderTimeLT.size()==0){
            for (Orders orders : orderTimeLT) {
                orders.setStatus(Orders.CANCELLED);//已取消
                orders.setCancelReason("订单超时，已取消");
                orders.setCheckoutTime(LocalDateTime.now());//订单的取消时间
                orderMapper.update(orders);//更新数据库


            }

        }


    }

    @Scheduled(cron = "0 0 1 * * *")//在每天一一点执行
    public void processDeliveryOrder(){
        //处理一值处于派送中的订单
        log.info("定时处理处于派送汇总的订单:{}", LocalDateTime.now());
        LocalDateTime time = LocalDateTime.now().plusMinutes(-60);
        List<Orders> orderTimeLT = orderMapper.getBystatusAndOrderTimeLT(Orders.DELIVERY_IN_PROGRESS, time);
        //遍历集合处理取消订单
        if(orderTimeLT.isEmpty()&&orderTimeLT.size()==0) {
            for (Orders orders : orderTimeLT) {
                orders.setStatus(Orders.COMPLETED);//已完成
                orders.setCancelReason("订单派送超时，已取消");
                orders.setCheckoutTime(LocalDateTime.now());//订单的取消时间
                orderMapper.update(orders);//更新数据库


            }


        }
    }

}
