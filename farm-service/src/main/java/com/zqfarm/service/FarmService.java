package com.zqfarm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqfarm.entity.Farm;
import com.zqfarm.entity.dto.FarmDTO;
import com.zqfarm.entity.enums.FarmStatus;

public interface FarmService {

    Farm registerFarm(FarmDTO farmDTO, Long ownerId);

    Farm updateFarm(Long farmId, FarmDTO farmDTO);

    Farm getFarmById(Long farmId);

    Page<Farm> listFarms(int pageNum, int pageSize, String province, String city, FarmStatus status);

    Farm approveFarm(Long farmId);

    Farm suspendFarm(Long farmId);

    boolean isFarmOwner(Long farmId, Long userId);
}
