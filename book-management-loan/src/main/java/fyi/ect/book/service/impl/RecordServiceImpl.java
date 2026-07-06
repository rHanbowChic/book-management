package fyi.ect.book.service.impl;

import com.github.pagehelper.PageHelper;
import fyi.ect.book.mapper.RecordMapper;
import fyi.ect.book.pojo.*;
import fyi.ect.book.service.RecordService;
import fyi.ect.common.RedisKeys;
import fyi.ect.common.exception.MyCustomException;
import fyi.ect.common.result.ResponseStatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.validation.constraints.NotNull;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class RecordServiceImpl implements RecordService {
    @Autowired
    RecordMapper recordMapper;
    @Autowired
    RedisTemplate<String, Object> redisTemplate;

    @Override
    public List<Record> getAllRecords(int page, int size) {
        PageHelper.startPage(page, size);
        return recordMapper.selectAllRecords();
    }

    @Override
    public List<RecordDTO> getAllRecordDTOs(int page, int size) {
        PageHelper.startPage(page, size);
        return recordMapper.selectAllRecordDTOs();
    }

    @Override
    public boolean recordExists(@NotNull Record record) {
        return recordMapper.selectRecordCountById(record.getId()) > 0;
    }

    @Override
    public boolean recordWithThisIdExists(int id) {
        return recordMapper.selectRecordCountById(id) > 0;
    }

    @Override
    public Record getRecordById(int id) {
        return getRecordById(null, id);
    }

    @Override
    public Record getRecordById(Integer uid, int id) {
        Record record =
                (Record) redisTemplate.opsForValue().get(RedisKeys.RECORD_ID_PREFIX + id);
        if (record == null) {
            record = recordMapper.selectRecordById(id);
            redisTemplate.opsForValue().set(RedisKeys.RECORD_ID_PREFIX + id, record);
        }
        if (uid != null && record.getUid() != uid) {
            throw new MyCustomException(ResponseStatusEnum.NO_AUTH);
        }

        return record;
    }

    @Override
    public List<RecordDTO> listRecordDTOsByUserId(int uid, int page, int size) {
        PageHelper.startPage(page, size);
        return recordMapper.listRecordDTOsByUserId(uid);
    }


    @Override
    public List<RecordDTO> listRecordDTOsByUser(@NotNull User user, int page, int size) {
        PageHelper.startPage(page, size);
        return recordMapper.listRecordDTOsByUserId(user.getId());
    }

    @Override
    public List<Record> listRecordsByBook(@NotNull Book book) {
        return recordMapper.listRecordsByBook(book);
    }

    @Override
    public boolean saveRecord(@NotNull Record record) {
        boolean success;
        if (recordExists(record)) {
            success = recordMapper.updateRecord(record) > 0;
        }
        else {
            success = recordMapper.insertRecord(record) > 0;
        }
        redisTemplate.delete(RedisKeys.RECORD_ID_PREFIX + record.getId());
        return success;
    }

    @Override
    public boolean removeRecord(@NotNull Record record) {
        boolean success = recordMapper.deleteRecord(record) > 0;
        redisTemplate.delete(RedisKeys.RECORD_ID_PREFIX + record.getId());
        return success;
    }

    @Override
    public List<DailyLoanRecordStatisticsItem> listDailyStatistics(int pastDays) {
        List<DailyLoanRecordStatisticsItem> statistics =
                (List<DailyLoanRecordStatisticsItem>)
                redisTemplate.opsForValue().get(RedisKeys.STATISTICS_PREFIX+"daily_loan_record:"+pastDays);
        if (statistics != null) return statistics;
        statistics = recordMapper.listDailyLoanRecordStatistics(pastDays);
        redisTemplate.opsForValue().set(
                RedisKeys.STATISTICS_PREFIX+"daily_loan_record",
                statistics, 5, TimeUnit.MINUTES);
        return statistics;

    }

}
