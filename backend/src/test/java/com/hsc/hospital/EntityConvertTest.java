package com.hsc.hospital;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.hsc.hospital.entity.convert.DoctorConvert;
import com.hsc.hospital.entity.convert.OrderConvert;
import com.hsc.hospital.entity.convert.PatientConvert;
import com.hsc.hospital.entity.po.Doctor;
import com.hsc.hospital.entity.po.Orders;
import com.hsc.hospital.entity.po.Patient;
import com.hsc.hospital.entity.vo.DoctorVo;
import com.hsc.hospital.entity.vo.OrderVo;
import com.hsc.hospital.entity.vo.PatientVo;
import org.junit.jupiter.api.Test;

class EntityConvertTest {

  private final DoctorConvert doctorConvert = new DoctorConvert();
  private final PatientConvert patientConvert = new PatientConvert();
  private final OrderConvert orderConvert = new OrderConvert(doctorConvert, patientConvert);

  @Test
  void doctorConvertExcludesPassword() {
    Doctor doctor = new Doctor();
    doctor.setDId(1);
    doctor.setDPassword("secret");
    doctor.setDName("张医生");
    doctor.setDSection("内科");

    DoctorVo vo = doctorConvert.toVo(doctor);

    assertEquals(1, vo.getDId());
    assertEquals("张医生", vo.getDName());
    assertEquals("内科", vo.getDSection());
  }

  @Test
  void patientConvertExcludesPassword() {
    Patient patient = new Patient();
    patient.setPId(2);
    patient.setPPassword("secret");
    patient.setPName("李四");

    PatientVo vo = patientConvert.toVo(patient);

    assertEquals(2, vo.getPId());
    assertEquals("李四", vo.getPName());
  }

  @Test
  void orderConvertMapsJoinedFields() {
    Orders order = new Orders();
    order.setOId(10);
    order.setPId(2);
    order.setDName("王医生");
    order.setPName("李四");

    OrderVo vo = orderConvert.toVo(order);

    assertEquals(10, vo.getOId());
    assertEquals("王医生", vo.getDName());
    assertEquals("李四", vo.getPName());
    assertNull(vo.getDoctor());
  }
}

