package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.ReportService;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;

/*数据统计接口
* */
@RestController
@RequestMapping("/admin/report")
@Slf4j
@Api(tags = "数据统计接口")
public class ReportController {
    @Autowired
    private ReportService reportService;
    @GetMapping("/turnoverStatistics")
    @ApiOperation("营业额统计方法")
    public Result<TurnoverReportVO> turnoverStatistics(

            @DateTimeFormat(pattern = "yyyy-MM-dd")//指定传进来的begin数据是这个类型的
            LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd")//同上对输入的格式进行固定
            LocalDate end){
        TurnoverReportVO turnoverStatistics = reportService.getTurnoverStatistics(begin, end);
        log.info("营业额的数据统计:{}---,{}",begin,end);
        return Result.success(turnoverStatistics);
    }
    /*
    * 用户数量统计
    * */
    @GetMapping("/userStatistics")
    public Result<UserReportVO> userStatistics( @DateTimeFormat(pattern = "yyyy-MM-dd")//指定传进来的begin数据是这个类型的
                                                    LocalDate begin,
                                                @DateTimeFormat(pattern = "yyyy-MM-dd")//同上对输入的格式进行固定
                                                    LocalDate end){

        log.info("用户数据统计:{},{}",begin,end);
        UserReportVO userReportVO = reportService.UserReportVO(begin, end);
        return Result.success(userReportVO);

    }
    /*
    * */
    @GetMapping("/ordersStatistics")
    public Result<OrderReportVO> ordersStatistics(@DateTimeFormat(pattern = "yyyy-MM-dd")//指定传进来的begin数据是这个类型的
                                                LocalDate begin,
                                                  @DateTimeFormat(pattern = "yyyy-MM-dd")//同上对输入的格式进行固定
                                                LocalDate end){

        log.info("订单统计:{},{}",begin,end);
        OrderReportVO orderStatistics = reportService.getOrderStatistics(begin, end);
        return Result.success(orderStatistics);

    }
    /*销量排名
     * */
    @GetMapping("/top10")
    public Result<SalesTop10ReportVO> top10(@DateTimeFormat(pattern = "yyyy-MM-dd")//指定传进来的begin数据是这个类型的
                                                  LocalDate begin,
                                            @DateTimeFormat(pattern = "yyyy-MM-dd")//同上对输入的格式进行固定
                                                  LocalDate end){

        log.info("销量排名top10:{},{}",begin,end);
        SalesTop10ReportVO salesTop10ReportVO = reportService.top10(begin, end);
        return Result.success(salesTop10ReportVO);

    }


}
