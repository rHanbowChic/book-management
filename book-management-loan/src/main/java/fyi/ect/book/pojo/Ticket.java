package fyi.ect.book.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.sql.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "罚单")
public class Ticket {
    @Schema(description = "ID", example = "1")
    private int id;
    @Schema(description = "用户ID", example = "1")
    private int uid;
    @Schema(description = "借阅记录ID", example = "1")
    private int rid;
    @Schema(description = "起始日期", example = "2020-01-01")
    private Date createdAt;
    @Schema(description = "处罚原因", example = "逾期未还")
    private String description;
    @Schema(description = "罚金金额（元）", example = "50")
    private BigDecimal amount;
    @Schema(description = "是否已缴清", example = "false")
    private boolean paid;
    @Schema(description = "支付方法", example = "微信支付")
    private String paymentMethod;
    @Schema(description = "账单号", example = "4200002143202001019876543210")
    private String transactionId;
    @Schema(description = "备注", example = "书被老鼠啃了")
    private String note;
}
