package fyi.ect.book.service.impl;

import fyi.ect.book.mapper.RecordMapper;
import fyi.ect.book.pojo.Record;
import fyi.ect.common.RedisKeys;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Date;

@ExtendWith(MockitoExtension.class)
public class RecordServiceTest {

    @InjectMocks
    RecordServiceImpl recordService;

    @Mock
    RecordMapper recordMapper;
    @Mock
    RedisTemplate<String, Object> redisTemplate;

    @Test
    void testSaveRecord_RecordAlreadyExists_ReturnsTrue() {
        Record record = new Record(
                1,
                1,
                1,
                new Date(System.currentTimeMillis()),
                new Date(System.currentTimeMillis() + 24L*60*60*1000),
                null
        );

        when(recordMapper.selectRecordCountById(1)).thenReturn(1);
        when(recordMapper.updateRecord(record)).thenReturn(1);
        when(redisTemplate.delete(RedisKeys.RECORD_ID_PREFIX + 1)).thenReturn(true);

        assertTrue(recordService.saveRecord(record));

        verify(recordMapper).updateRecord(record);

    }

    @Test
    void testSaveRecord_RecordDoesNotExist_ReturnsTrue() {
        Record record = new Record(
                1,
                1,
                1,
                new Date(System.currentTimeMillis()),
                new Date(System.currentTimeMillis() + 24L*60*60*1000),
                null
        );

        when(recordMapper.selectRecordCountById(1)).thenReturn(0);
        when(recordMapper.insertRecord(record)).thenReturn(1);
        when(redisTemplate.delete(RedisKeys.RECORD_ID_PREFIX + 1)).thenReturn(true);

        assertTrue(recordService.saveRecord(record));

        verify(recordMapper).insertRecord(record);
    }
}
