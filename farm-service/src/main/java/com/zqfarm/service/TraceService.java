package com.zqfarm.service;

import com.zqfarm.entity.dto.TraceDTO;
import com.zqfarm.entity.dto.TraceDTO.TimelineItem;

import java.util.List;

public interface TraceService {

    TraceDTO getTraceInfo(String traceCode);

    List<TimelineItem> getTraceTimeline(String traceCode);

    void recordTraceQuery(String traceCode, String ip);
}
