package me.feseis.fish.logistics.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

/**
 * 揽收身份证照片取证。只写不读，查看入口后续再补。
 */
public interface WaybillPickupEvidenceMapper {

    @Insert("INSERT INTO waybill_pickup_evidence "
            + "(waybill_id, waybill_no, photo_path, staff_id, staff_name) "
            + "VALUES (#{waybillId}, #{waybillNo}, #{photoPath}, #{staffId}, #{staffName})")
    int insert(@Param("waybillId") String waybillId,
               @Param("waybillNo") String waybillNo,
               @Param("photoPath") String photoPath,
               @Param("staffId") String staffId,
               @Param("staffName") String staffName);
}
