package com.zhiwei.service;

import com.zhiwei.entity.Ad;
import com.zhiwei.entity.AdPosition;
import com.zhiwei.mapper.AdMapper;
import com.zhiwei.mapper.AdPositionMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdService {

    private final AdMapper adMapper;
    private final AdPositionMapper adPositionMapper;

    public AdService(AdMapper adMapper, AdPositionMapper adPositionMapper) {
        this.adMapper = adMapper;
        this.adPositionMapper = adPositionMapper;
    }

    public List<Ad> listByPosition(Long positionId) {
        return adMapper.selectByPosition(positionId, LocalDateTime.now());
    }

    public List<Ad> listByPositionCode(String code) {
        AdPosition pos = adPositionMapper.selectByCode(code);
        if (pos == null) return List.of();
        return adMapper.selectByPosition(pos.getId(), LocalDateTime.now());
    }

    public List<AdPosition> listPositions() {
        return adPositionMapper.selectAll();
    }
}
