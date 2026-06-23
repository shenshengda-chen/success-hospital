package com.hsc.hospital.cache;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class CacheEvictService {

    private final HospitalCacheService hospitalCacheService;

    public void evictSectionList() {
        hospitalCacheService.delete(CacheKeyConstants.sectionList());
    }

    public void evictDoctorBySection(String section) {
        if (StringUtils.isNotBlank(section)) {
            hospitalCacheService.delete(CacheKeyConstants.doctorBySection(section));
        }
    }

    public void evictArrange(String arTime, String section) {
        if (StringUtils.isNotBlank(arTime) && StringUtils.isNotBlank(section)) {
            hospitalCacheService.delete(CacheKeyConstants.arrange(arTime, section));
        }
    }

    public void evictAllNoticeLists() {
        hospitalCacheService.delete(Arrays.asList(
                CacheKeyConstants.noticeList("all"),
                CacheKeyConstants.noticeList("doctor"),
                CacheKeyConstants.noticeList("patient")
        ));
    }

    public void evictDoctorRelated(String oldSection, String newSection) {
        evictSectionList();
        evictDoctorBySection(oldSection);
        if (!StringUtils.equals(oldSection, newSection)) {
            evictDoctorBySection(newSection);
        }
    }
}
