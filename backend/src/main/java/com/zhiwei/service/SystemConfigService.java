package com.zhiwei.service;

import com.zhiwei.entity.SystemConfig;
import com.zhiwei.mapper.SystemConfigMapper;
import org.springframework.stereotype.Service;

@Service
public class SystemConfigService {

    private final SystemConfigMapper systemConfigMapper;

    public SystemConfigService(SystemConfigMapper systemConfigMapper) {
        this.systemConfigMapper = systemConfigMapper;
    }

    public String get(String key) {
        SystemConfig c = systemConfigMapper.selectByKey(key);
        return c != null ? c.getConfigValue() : null;
    }

    public void set(String key, String value) {
        if (systemConfigMapper.selectByKey(key) != null) {
            systemConfigMapper.updateByKey(key, value);
        } else {
            SystemConfig c = new SystemConfig();
            c.setConfigKey(key);
            c.setConfigValue(value);
            systemConfigMapper.insert(c);
        }
    }
}
