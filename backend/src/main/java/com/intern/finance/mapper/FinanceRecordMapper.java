package com.intern.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.intern.finance.entity.FinanceRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FinanceRecordMapper extends BaseMapper<FinanceRecord> {
}
