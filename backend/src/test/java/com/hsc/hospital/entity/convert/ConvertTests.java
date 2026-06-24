package com.hsc.hospital.entity.convert;

import com.hsc.hospital.entity.dto.request.*;
import com.hsc.hospital.entity.po.*;
import com.hsc.hospital.entity.vo.*;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ConvertTests {

    @Test
    public void testAnnouncementConvert() {
        AnnouncementConvert convert = new AnnouncementConvert();

        assertNull(convert.toVo(null));
        assertNull(convert.toPo(null));
        assertTrue(convert.toVoList(null).isEmpty());
        assertTrue(convert.toVoList(Collections.emptyList()).isEmpty());

        Announcement po = new Announcement();
        po.setId(1);
        po.setTitle("Test Title");
        po.setContent("Test Content");
        po.setPublisherId(1);
        po.setPublisherName("Test Publisher");
        po.setTargetType("1");
        po.setPublishTime(new java.util.Date());
        po.setStatus(1);

        AnnouncementVo vo = convert.toVo(po);
        assertEquals(po.getId(), vo.getId());
        assertEquals(po.getTitle(), vo.getTitle());

        List<AnnouncementVo> voList = convert.toVoList(Collections.singletonList(po));
        assertEquals(1, voList.size());

        AnnouncementListVo listVo = convert.toListVo(Collections.singletonList(po));
        assertEquals(1, listVo.getAnnouncementList().size());

        AddAnnouncementRequest req = new AddAnnouncementRequest();
        req.setTitle("Test Title");
        req.setContent("Test Content");
        req.setPublisherId(1);
        req.setPublisherName("Test Publisher");
        req.setTargetType("1");

        Announcement newPo = convert.toPo(req);
        assertEquals(req.getTitle(), newPo.getTitle());
    }

    @Test
    public void testArrangeConvert() {
        DoctorConvert doctorConvert = new DoctorConvert();
        ArrangeConvert convert = new ArrangeConvert(doctorConvert);

        assertNull(convert.toVo(null));
        assertTrue(convert.toVoList(null).isEmpty());
        assertTrue(convert.toVoList(Collections.emptyList()).isEmpty());
        assertNull(convert.toPo(null));

        Arrange po = new Arrange();
        po.setArId("1");
        po.setArTime("Morning");
        po.setDId(1);

        ArrangeVo vo = convert.toVo(po);
        assertEquals(po.getArId(), vo.getArId());

        List<ArrangeVo> voList = convert.toVoList(Collections.singletonList(po));
        assertEquals(1, voList.size());

        AddArrangeRequest addReq = new AddArrangeRequest();
        addReq.setArId("1");
        addReq.setArTime("Morning");
        addReq.setDId(1);
        Arrange po2 = convert.toPo(addReq);
        assertEquals(addReq.getArId(), po2.getArId());
    }

    @Test
    public void testBedConvert() {
        BedConvert convert = new BedConvert();

        assertNull(convert.toVo(null));
        assertTrue(convert.toVoList(null).isEmpty());
        assertTrue(convert.toVoList(Collections.emptyList()).isEmpty());
        assertNull(convert.toPo((AddBedRequest) null));
        assertNull(convert.toPo((UpdateBedRequest) null));

        Bed po = new Bed();
        po.setBId(1);
        po.setBReason("reason");
        po.setBState(1);

        BedVo vo = convert.toVo(po);
        assertEquals(po.getBId(), vo.getBId());

        List<BedVo> voList = convert.toVoList(Collections.singletonList(po));
        assertEquals(1, voList.size());

        AddBedRequest addReq = new AddBedRequest();
        addReq.setPId(1);
        addReq.setDId(1);
        Bed po2 = convert.toPo(addReq);
        assertEquals(addReq.getPId(), po2.getPId());

        UpdateBedRequest updateReq = new UpdateBedRequest();
        updateReq.setBId(1);
        updateReq.setBReason("reason");
        Bed po3 = convert.toPo(updateReq);
        assertEquals(updateReq.getBId(), po3.getBId());
    }

    @Test
    public void testCheckConvert() {
        CheckConvert convert = new CheckConvert();

        assertNull(convert.toVo(null));
        assertTrue(convert.toVoList(null).isEmpty());
        assertTrue(convert.toVoList(Collections.emptyList()).isEmpty());
        assertNull(convert.toPo((AddCheckRequest) null));
        assertNull(convert.toPo((UpdateCheckRequest) null));

        Checks po = new Checks();
        po.setChId(1);
        po.setChName("name");

        CheckVo vo = convert.toVo(po);
        assertEquals(po.getChId(), vo.getChId());

        List<CheckVo> voList = convert.toVoList(Collections.singletonList(po));
        assertEquals(1, voList.size());

        AddCheckRequest addReq = new AddCheckRequest();
        addReq.setChId(1);
        addReq.setChName("name");
        addReq.setChPrice(10.0);
        Checks po2 = convert.toPo(addReq);
        assertEquals(addReq.getChName(), po2.getChName());

        UpdateCheckRequest updateReq = new UpdateCheckRequest();
        updateReq.setChId(1);
        updateReq.setChName("name");
        Checks po3 = convert.toPo(updateReq);
        assertEquals(updateReq.getChId(), po3.getChId());
    }

    @Test
    public void testDoctorConvert() {
        DoctorConvert convert = new DoctorConvert();

        assertNull(convert.toVo(null));
        assertTrue(convert.toVoList(null).isEmpty());
        assertTrue(convert.toVoList(Collections.emptyList()).isEmpty());
        assertNull(convert.toPo((AddDoctorRequest) null));
        assertNull(convert.toPo((UpdateDoctorRequest) null));

        Doctor po = new Doctor();
        po.setDId(1);
        po.setDName("name");

        DoctorVo vo = convert.toVo(po);
        assertEquals(po.getDId(), vo.getDId());

        List<DoctorVo> voList = convert.toVoList(Collections.singletonList(po));
        assertEquals(1, voList.size());

        AddDoctorRequest addReq = new AddDoctorRequest();
        addReq.setDId(1);
        addReq.setDName("name");
        Doctor po2 = convert.toPo(addReq);
        assertEquals(addReq.getDId(), po2.getDId());

        UpdateDoctorRequest updateReq = new UpdateDoctorRequest();
        updateReq.setDId(1);
        updateReq.setDName("name");
        Doctor po3 = convert.toPo(updateReq);
        assertEquals(updateReq.getDId(), po3.getDId());
    }

    @Test
    public void testDrugConvert() {
        DrugConvert convert = new DrugConvert();

        assertNull(convert.toVo(null));
        assertTrue(convert.toVoList(null).isEmpty());
        assertTrue(convert.toVoList(Collections.emptyList()).isEmpty());
        assertNull(convert.toPo((AddDrugRequest) null));
        assertNull(convert.toPo((UpdateDrugRequest) null));

        Drug po = new Drug();
        po.setDrId(1);
        po.setDrName("name");

        DrugVo vo = convert.toVo(po);
        assertEquals(po.getDrId(), vo.getDrId());

        List<DrugVo> voList = convert.toVoList(Collections.singletonList(po));
        assertEquals(1, voList.size());

        AddDrugRequest addReq = new AddDrugRequest();
        addReq.setDrId(1);
        addReq.setDrNumber(10);
        addReq.setDrName("name");
        addReq.setDrPrice(10.0);
        Drug po2 = convert.toPo(addReq);
        assertEquals(addReq.getDrName(), po2.getDrName());

        UpdateDrugRequest updateReq = new UpdateDrugRequest();
        updateReq.setDrId(1);
        updateReq.setDrNumber(10);
        updateReq.setDrName("name");
        updateReq.setDrPrice(10.0);
        Drug po3 = convert.toPo(updateReq);
        assertEquals(updateReq.getDrId(), po3.getDrId());
    }

    @Test
    public void testOrderConvert() {
        DoctorConvert doctorConvert = new DoctorConvert();
        PatientConvert patientConvert = new PatientConvert();
        OrderConvert convert = new OrderConvert(doctorConvert, patientConvert);

        assertNull(convert.toVo(null));
        assertTrue(convert.toVoList(null).isEmpty());
        assertTrue(convert.toVoList(Collections.emptyList()).isEmpty());
        assertNull(convert.toPo((AddOrderRequest) null));
        assertNull(convert.toPo((UpdateOrderRequest) null));

        Orders po = new Orders();
        po.setOId(1);
        po.setPId(1);

        OrderVo vo = convert.toVo(po);
        assertEquals(po.getOId(), vo.getOId());

        List<OrderVo> voList = convert.toVoList(Collections.singletonList(po));
        assertEquals(1, voList.size());

        AddOrderRequest addReq = new AddOrderRequest();
        addReq.setPId(1);
        addReq.setDId(1);
        Orders po2 = convert.toPo(addReq);
        assertEquals(addReq.getPId(), po2.getPId());

        UpdateOrderRequest updateReq = new UpdateOrderRequest();
        updateReq.setOId(1);
        Orders po3 = convert.toPo(updateReq);
        assertEquals(updateReq.getOId(), po3.getOId());
    }

    @Test
    public void testPatientConvert() {
        PatientConvert convert = new PatientConvert();

        assertNull(convert.toVo(null));
        assertTrue(convert.toVoList(null).isEmpty());
        assertTrue(convert.toVoList(Collections.emptyList()).isEmpty());
        assertNull(convert.toPo((AddPatientRequest) null));
        assertNull(convert.toPo((UpdatePatientRequest) null));

        Patient po = new Patient();
        po.setPId(1);
        po.setPName("name");

        PatientVo vo = convert.toVo(po);
        assertEquals(po.getPId(), vo.getPId());

        List<PatientVo> voList = convert.toVoList(Collections.singletonList(po));
        assertEquals(1, voList.size());

        AddPatientRequest addReq = new AddPatientRequest();
        addReq.setPId(1);
        addReq.setPName("name");
        Patient po2 = convert.toPo(addReq);
        assertEquals(addReq.getPId(), po2.getPId());

        UpdatePatientRequest updateReq = new UpdatePatientRequest();
        updateReq.setPId(1);
        updateReq.setPName("name");
        Patient po3 = convert.toPo(updateReq);
        assertEquals(updateReq.getPId(), po3.getPId());
    }
}
