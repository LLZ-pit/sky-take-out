package com.sky.service.impl;


import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
public class ReportServiceImpl implements ReportService {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;
    /*对指定时间的营业额进行查询 对订单表查询
    * */
    @Override
    public TurnoverReportVO getTurnoverStatistics(LocalDate begin, LocalDate end) {

        //TurnoverReportVO
        /*
        *
        *  //日期，以逗号分隔，例如：2022-10-01,2022-10-02,2022-10-03
    private String dateList;

    //营业额，以逗号分隔，例如：406.0,1520.0,75.0
    private String turnoverList;
    * */
        //返回所需要的数据有两个集合一个是时间的集合 另一个是每天的营业额的数据
        List<LocalDate> list = new ArrayList<>();//当前集合用于存放从begin到end这个日期范围的每天的日期
        list.add(begin);
        while(!(begin.equals(end))){
           begin =  begin.plusDays(1);
            list.add(begin);
        }
        /*查询每一天的营业额数据 因为营业额是和日期相对应的所以要先将日期查询出来再根据日期查询营业额数据
        * */
        //将查到的营业额放在Double集合中
        List<Double> tuenoverList = new ArrayList<Double>();

        for (LocalDate date : list) {
            //查询date对应的营业额 营业额是状态为已完成的订单的合计 where date=#{date} and status =
            LocalDateTime BeginDateTime = LocalDateTime.of(date, LocalTime.MIN);//因为date只用年月日没时分秒 所以就用这个方法把前面的和后面的时分秒构成一个数据
            //这个就一这一天的开始时间
            //获取结束时间
            LocalDateTime EndDateTime = LocalDateTime.of(date, LocalTime.MAX);//这一天的结束时间
            Map map = new HashMap();
            map.put("begin", BeginDateTime);
            map.put("end", EndDateTime);
            map.put("status", Orders.COMPLETED);
            Double turnover = orderMapper.sumByMap(map);
           turnover = turnover == null ? 0.00 : turnover;
            tuenoverList.add(turnover);
        }
        return TurnoverReportVO.builder()
                .dateList(StringUtils.join(list, ","))
                .turnoverList(StringUtils.join(tuenoverList, ","))
                .build();


    }
/*
* 用户统计
* */
    @Override
    public UserReportVO UserReportVO(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = new ArrayList<>();//存放从begin到end之间每天对应的日期
        dateList.add(begin);
       while(!begin.equals(end)){
           begin = begin.plusDays(1);
           dateList.add(begin);
       }
       /*统计对应的每一天对应的用户数量
       * */
        List<Integer> newUserList = new ArrayList<>();//用来存每天新增的用户数量
        List<Integer> totalUserList = new ArrayList<>();//统计每一天总的用户数量
        //select count(id) from user where creat_time<?? and creat_time>??
        for (LocalDate date : dateList) {
            LocalDateTime BeginDateTime = LocalDateTime.of(date, LocalTime.MIN);//因为date只用年月日没时分秒 所以就用这个方法把前面的和后面的时分秒构成一个数据
            //这个就一这一天的开始时间
            //获取结束时间
            LocalDateTime EndDateTime = LocalDateTime.of(date, LocalTime.MAX);//这一天的结束时间
            Map map = new HashMap();
            map.put("end",EndDateTime);
            //要查询总的用户数量
            Integer totalNumber = userMapper.countByMap(map);
            totalNumber = totalNumber == 0? 0 :totalNumber;
            map.put("begin",BeginDateTime);
            //查询新增的用户数量
            Integer userNumber = userMapper.countByMap(map);
            userNumber = userNumber ==0 ? 0 :userNumber;
            totalUserList.add(totalNumber);
            newUserList.add(userNumber);
        }
        //将集合转化UserReportVO为类型来返回
        return UserReportVO.builder().newUserList(StringUtils.join(newUserList,","))
                .totalUserList(StringUtils.join(totalUserList,","))
                .dateList(StringUtils.join(dateList,","))
                .build();




    }

    @Override
    public OrderReportVO getOrderStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = new ArrayList<>();//存放从begin到end之间每天对应的日期
        dateList.add(begin);
        while(!begin.equals(end)){
            begin = begin.plusDays(1);
            dateList.add(begin);
        }
        //遍历dateList的集合查询每一天的有效订单数和订单总数
        //定义两个集合用来存放订单总数和有效订单数
        List<Integer> totalList = new ArrayList<>();//订单总数
        List<Integer> vaildOrderList = new ArrayList<>();//有效订单数

            for (LocalDate date : dateList) {
                LocalDateTime BeginDateTime = LocalDateTime.of(date, LocalTime.MIN);//因为date只用年月日没时分秒 所以就用这个方法把前面的和后面的时分秒构成一个数据
                //这个就一这一天的开始时间
                //获取结束时间
                LocalDateTime EndDateTime = LocalDateTime.of(date, LocalTime.MAX);//这一天的结束时间
                Map map = new HashMap();
                map.put("begin", BeginDateTime);
                map.put("end", EndDateTime);
                map.put("status", Orders.COMPLETED);
                Integer vaildOrderCount = orderMapper.countByMap(map);//有效订单总数
                map.put("status",null);
                Integer totalNumber = orderMapper.countByMap(map);//订单总数
                totalList.add(totalNumber);//总订单数
                vaildOrderList.add(vaildOrderCount);//有效订单数
            }
            //订单总数不能直接用集合的长度


        Integer totalOrderCount = totalList.stream().reduce(Integer::sum).get();//对集合进行遍历并求出求和集合的长度是天数对应的value才是订单;
        Integer vailOrderCount = vaildOrderList.stream().reduce(Integer::sum).get();//有效订单数
        //订单总数为0会导致订单除法错误
        Double orderCompletionRate = 0.0;
        if(totalOrderCount!=0){
            orderCompletionRate =1.0* vailOrderCount/totalOrderCount;

        }


        return OrderReportVO.builder()
                .dateList(StringUtils.join(dateList,","))
                .validOrderCountList(StringUtils.join(vaildOrderList,","))
                .orderCountList(StringUtils.join(totalList,","))
                .totalOrderCount(totalOrderCount)
                .validOrderCount(vailOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .build();
    }

    /*
    * 统计指定时间内的销量前十的菜品
    * */
    @Override
    public SalesTop10ReportVO top10(LocalDate begin, LocalDate end) {
//查两张表 select  od.name sum(od.number) from order_detail od , orders o where od.order_id = o.id
        LocalDateTime DateBegin = LocalDateTime.of(begin,LocalTime.MIN);
        LocalDateTime DateEnd = LocalDateTime.of(end, LocalTime.MAX);
        //定义两个集合用来存放姓名和数量
        List<String> NameList = new ArrayList<>();//存放姓名
        List<Integer> NumberList = new ArrayList<>();//存放数量
        List<GoodsSalesDTO> salesTop10 = orderMapper.getSalesTop10(DateBegin, DateEnd);
        for (GoodsSalesDTO dto : salesTop10) {
            String name = dto.getName();
            Integer number = dto.getNumber();
            NameList.add(name);
            NumberList.add(number);
        }
        return SalesTop10ReportVO.builder()
                .nameList(StringUtils.join(NameList,","))
                .numberList(StringUtils.join(NumberList,","))
                .build();
    }
}
