package com.hsc.hospital.service.serviceImpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hsc.hospital.cache.CacheEvictService;
import com.hsc.hospital.cache.CacheKeyConstants;
import com.hsc.hospital.cache.CacheTtlConstants;
import com.hsc.hospital.cache.HospitalCacheService;
import com.hsc.hospital.cache.SlotCacheService;
import com.hsc.hospital.entity.po.Arrange;
import com.hsc.hospital.entity.po.Doctor;
import com.hsc.hospital.mapper.ArrangeMapper;
import com.hsc.hospital.mapper.DoctorUserMapper;
import com.hsc.hospital.service.ArrangeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

//排班 服务层
@Slf4j
@Service("ArrangeService")
@RequiredArgsConstructor
public class ArrangeServiceImpl extends ServiceImpl<ArrangeMapper, Arrange> implements ArrangeService {

    private static final int DEFAULT_SLOTS = 20;

    private final ArrangeMapper arrangeMapper;
    private final DoctorUserMapper doctorUserMapper;
    private final HospitalCacheService hospitalCacheService;
    private final SlotCacheService slotCacheService;
    private final CacheEvictService cacheEvictService;

    /** 通过日期查询排班 @param arTime 排班时间 @param dSection 科室 @return 排班信息 */
    @Override
    public List<Arrange> findArrange(String arTime, String dSection) {
        List<Arrange> arranges = hospitalCacheService.getOrLoadList(
                CacheKeyConstants.arrange(arTime, dSection),
                Arrange.class,
                () -> arrangeMapper.findByTime(arTime, dSection),
                CacheTtlConstants.ARRANGE
        );
        overlayRemainingSlots(arranges);
        return arranges;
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

    /** 添加排班 @param arrange 排班信息 @return 结果 */
    public Boolean addArrange(Arrange arrange) {
        Arrange existArrange = this.getById(arrange.getArId());
        if (existArrange != null) {
            return Boolean.FALSE;
        }
        boolean saved = this.save(arrange);
        if (saved) {
            int remaining = resolveRemainingSlots(arrange);
            slotCacheService.initSlot(arrange.getArId(), remaining);
            evictArrangeCache(arrange);
        }
        return saved;
    }

    /** 删除排班 @param arId 排班id @return 结果 */
    public Boolean deleteArrange(String arId) {
        Arrange existArrange = this.getById(arId);
        if (existArrange == null) {
            return Boolean.FALSE;
        }
        boolean removed = this.removeById(arId);
        if (removed) {
            slotCacheService.deleteSlot(arId);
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
