package fyi.ect.book.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookRecordStatisticsItem {
    private String title;
    private int recordAmount;
}
