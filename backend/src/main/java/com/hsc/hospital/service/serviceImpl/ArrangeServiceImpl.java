package com.hsc.hospital.service.serviceImpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hsc.hospital.cache.CacheEvictService;
import com.hsc.hospital.cache.CacheKeyConstants;
import com.hsc.hospital.cache.CacheTtlConstants;
import com.hsc.hospital.cache.HospitalCacheService;
import com.hsc.hospital.cache.SlotCacheService;
import com.hsc.hospital.cache.SlotLockService;
import com.hsc.hospital.entity.convert.ArrangeConvert;
import com.hsc.hospital.entity.dto.request.AddArrangeRequest;
import com.hsc.hospital.entity.po.Arrange;
import com.hsc.hospital.entity.po.Doctor;
import com.hsc.hospital.entity.vo.ArrangeVo;
import com.hsc.hospital.mapper.ArrangeMapper;
import com.hsc.hospital.mapper.DoctorUserMapper;
import com.hsc.hospital.service.ArrangeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service("ArrangeService")
@RequiredArgsConstructor
public class ArrangeServiceImpl extends ServiceImpl<ArrangeMapper, Arrange> implements ArrangeService {

    private static final int DEFAULT_SLOTS = 20;

    private final ArrangeMapper arrangeMapper;
    private final DoctorUserMapper doctorUserMapper;
    private final HospitalCacheService hospitalCacheService;
    private final SlotCacheService slotCacheService;
    private final SlotLockService slotLockService;
    private final CacheEvictService cacheEvictService;
    private final ArrangeConvert arrangeConvert;

    @Override
    public List<ArrangeVo> findArrange(String arTime, String dSection) {
        List<Arrange> arranges = hospitalCacheService.getOrLoadList(
                CacheKeyConstants.arrange(arTime, dSection),
                Arrange.class,
                () -> arrangeMapper.findByTime(arTime, dSection),
                CacheTtlConstants.ARRANGE
        );
        overlayRemainingSlots(arranges);
        return arrangeConvert.toVoList(arranges);
    }

    private void overlayRemainingSlots(List<Arrange> arranges) {
        if (arranges == null) {
            return;
        }
        for (Arrange arrange : arranges) {
            Integer slot = slotCacheService.getSlot(arrange.getArId());
            if (slot != null) {
                arrange.setRemainingSlots(slot);
            }
        }
    }

    @Override
    public Boolean addArrange(AddArrangeRequest request) {
        Arrange arrange = arrangeConvert.toPo(request);
        Arrange existArrange = this.getById(arrange.getArId());
        if (existArrange != null) {
            return Boolean.FALSE;
        }
        boolean saved = this.save(arrange);
        if (saved) {
            int remaining = resolveRemainingSlots(arrange);
            long ttl = SlotCacheService.calcTtlSeconds(arrange.getArTime());
            if (ttl > 0) {
                slotCacheService.initSlotWithTtl(arrange.getArId(), remaining, ttl);
            } else {
                slotCacheService.initSlot(arrange.getArId(), remaining);
            }
            evictArrangeCache(arrange);
        }
        return saved;
    }

    @Override
    public Boolean deleteArrange(String arId) {
        Arrange existArrange = this.getById(arId);
        if (existArrange == null) {
            return Boolean.FALSE;
        }
        boolean removed = this.removeById(arId);
        if (removed) {
            slotCacheService.deleteSlot(arId);
            slotLockService.deleteLock(arId);
            evictArrangeCache(existArrange);
        }
        return removed;
    }

    private int resolveRemainingSlots(Arrange arrange) {
        if (arrange.getRemainingSlots() != null) {
            return arrange.getRemainingSlots();
        }
        if (arrange.getTotalSlots() != null) {
            return arrange.getTotalSlots();
        }
        return DEFAULT_SLOTS;
    }

    private void evictArrangeCache(Arrange arrange) {
        Doctor doctor = doctorUserMapper.selectById(arrange.getDId());
        if (doctor != null) {
            cacheEvictService.evictArrange(arrange.getArTime(), doctor.getDSection());
        }
    }
}
