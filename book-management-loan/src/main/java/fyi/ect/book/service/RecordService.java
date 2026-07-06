package fyi.ect.book.service;

import fyi.ect.book.pojo.*;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface RecordService {
    List<Record> getAllRecords(int page, int size);

    List<RecordDTO> getAllRecordDTOs(int page, int size);

    boolean recordExists(@NotNull Record record);

    boolean recordWithThisIdExists(int id);

    Record getRecordById(int id);

    Record getRecordById(Integer uid, int id);

    List<RecordDTO> listRecordDTOsByUserId(int uid, int page, int size);

    List<RecordDTO> listRecordDTOsByUser(@NotNull User user, int page, int size);

    List<Record> listRecordsByBook(@NotNull Book book);

    boolean saveRecord(@NotNull Record record);

    boolean removeRecord(@NotNull Record record);

    List<DailyLoanRecordStatisticsItem> listDailyStatistics(int pastDays);
}
