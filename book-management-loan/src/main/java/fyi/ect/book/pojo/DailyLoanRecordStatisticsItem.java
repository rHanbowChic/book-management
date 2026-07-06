package fyi.ect.book.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "每日借阅统计项")
public class DailyLoanRecordStatisticsItem {
    @Schema(description = "距离今天过去的天数")
    private int pastDay;
    @Schema(description = "这一天的借阅记录数量")
    private int count;
}
