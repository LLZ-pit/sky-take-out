package com.sky.service;

import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;

import java.time.LocalDate;

public interface ReportService {

    TurnoverReportVO getTurnoverStatistics(LocalDate begin,LocalDate end);
/*销量统计
* */

    /*用户统计
    * */
   UserReportVO UserReportVO(LocalDate begin, LocalDate end);

}
