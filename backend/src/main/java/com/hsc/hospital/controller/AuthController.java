package com.hsc.hospital.controller;

import com.google.common.collect.Maps;
import com.hsc.hospital.common.R;
import com.hsc.hospital.entity.vo.user.AdminUserVo;
import com.hsc.hospital.entity.vo.user.DoctorUserVo;
import com.hsc.hospital.entity.vo.user.PatientUserVo;
import com.hsc.hospital.entity.vo.user.UnifiedLoginVo;
import com.hsc.hospital.service.AdminUserService;
import com.hsc.hospital.service.DoctorUserService;
import com.hsc.hospital.service.PatientUserService;
import com.hsc.hospital.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AdminUserService adminUserService;
    private final DoctorUserService doctorUserService;
    private final PatientUserService patientUserService;

    @PostMapping("login")
    public R<UnifiedLoginVo> login(
            @RequestParam("id") Integer id, 
            @RequestParam("password") String password) {
        
        AdminUserVo admin = adminUserService.login(id, password);
        DoctorUserVo doctor = doctorUserService.login(id, password);
        PatientUserVo patient = patientUserService.login(id, password);

        List<String> roles = new ArrayList<>();
        Map<String, String> tokenPayload = Maps.newHashMap();

        if (admin != null) {
            roles.add("管理员");
            tokenPayload.put("aId", String.valueOf(admin.getAId()));
            tokenPayload.put("aName", admin.getAName());
        }
        if (doctor != null) {
            roles.add("医生");
            tokenPayload.put("dId", String.valueOf(doctor.getDId()));
            tokenPayload.put("dName", doctor.getAName());
        }
        if (patient != null) {
            roles.add("患者");
            tokenPayload.put("pId", String.valueOf(patient.getPId()));
            tokenPayload.put("pName", patient.getPName());
            tokenPayload.put("pCard", patient.getPCard());
        }

        if (roles.isEmpty()) {
            return R.error("用户名或密码错误");
        }
        
        tokenPayload.put("roles", String.join(",", roles));
        String token = JwtUtil.generateToken(tokenPayload);
        String defaultRole = roles.get(0); // 优先级：管理员 > 医生 > 患者

        UnifiedLoginVo vo = new UnifiedLoginVo();
        vo.setToken(token);
        vo.setRoles(roles);
        vo.setDefaultRole(defaultRole);

        return R.ok(vo);
    }
}
