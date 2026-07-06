package fyi.ect.book.pojo;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "订阅记录")
public class Record {
    @Schema(description = "记录ID")
    private int id;
    @Schema(description = "图书ID")
    private int bid;
    @Schema(description = "用户ID")
    private int uid;
    @Schema(description = "借阅日期")
    private Date borrowDate;
    @Schema(description = "截止日期")
    private Date dueDate;
    @Schema(description = "归还日期")
    private Date returnDate;

    public Boolean checkOverdue() {
        return returnDate.after(dueDate);
    }
}
