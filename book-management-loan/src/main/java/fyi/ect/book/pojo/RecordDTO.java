package fyi.ect.book.pojo;

import lombok.Data;

import java.sql.Date;

@Data
public class RecordDTO {
    private int id;
    private int bid;
    private int uid;
    private String uname;
    private String bname;
    private Date borrowDate;
    private Date dueDate;
    private Date returnDate;
}
