package com.intern.finance.service;

import com.intern.finance.entity.SysOperationLog;
import com.intern.finance.mapper.SysOperationLogMapper;
import com.intern.finance.security.AuthUser;
import com.intern.finance.security.CurrentUserHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OperationLogService {

    private final SysOperationLogMapper operationLogMapper;

    public void log(String moduleName, String operationType, String requestUri, String requestMethod, String requestParam, int resultStatus) {
        SysOperationLog log = new SysOperationLog();
        try {
            AuthUser currentUser = CurrentUserHolder.get();
            log.setOperatorId(currentUser.getUserId());
            log.setOperatorName(currentUser.getUsername());
        } catch (Exception ignored) {
            log.setOperatorId(0L);
            log.setOperatorName("anonymous");
        }
        log.setModuleName(moduleName);
        log.setOperationType(operationType);
        log.setRequestUri(requestUri);
        log.setRequestMethod(requestMethod);
        log.setRequestParam(requestParam);
        log.setResultStatus(resultStatus);
        log.setOperationTime(LocalDateTime.now());
        operationLogMapper.insert(log);
    }
}
