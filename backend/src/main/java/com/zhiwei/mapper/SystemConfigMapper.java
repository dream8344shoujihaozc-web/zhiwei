package com.zhiwei.mapper;

import com.zhiwei.entity.SystemConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SystemConfigMapper {

    SystemConfig selectByKey(String configKey);

    int insert(SystemConfig c);

    int updateByKey(@Param("configKey") String configKey, @Param("configValue") String configValue);
}
