package me.feseis.fish.logistics.mapper;

import java.util.List;
import java.util.Optional;

import me.feseis.fish.logistics.mapper.model.InsuranceProductRow;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface InsuranceProductMapper {

    String COLUMNS = "insurance_product_id, product_name, coverage_amount, premium_amount, "
            + "enabled, remark, created_at ";

    @Select("SELECT " + COLUMNS + "FROM insurance_product WHERE enabled = 1 "
            + "ORDER BY coverage_amount, insurance_product_id")
    List<InsuranceProductRow> listEnabled();

    @Select("SELECT " + COLUMNS + "FROM insurance_product "
            + "WHERE insurance_product_id = #{id} AND enabled = 1")
    Optional<InsuranceProductRow> findEnabledById(@Param("id") long id);

    @Select("SELECT " + COLUMNS + "FROM insurance_product ORDER BY insurance_product_id DESC")
    List<InsuranceProductRow> listAll();

    @Select("SELECT " + COLUMNS + "FROM insurance_product WHERE insurance_product_id = #{id}")
    Optional<InsuranceProductRow> findById(@Param("id") long id);

    @Select("SELECT " + COLUMNS + "FROM insurance_product WHERE product_name = #{name} LIMIT 1")
    Optional<InsuranceProductRow> findByName(@Param("name") String name);

    @Insert("INSERT INTO insurance_product "
            + "(product_name, coverage_amount, premium_amount, enabled, remark) "
            + "VALUES (#{productName}, #{coverageAmount}, #{premiumAmount}, 1, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "insuranceProductId",
            keyColumn = "insurance_product_id")
    void insert(InsuranceProductRow row);

    @Update("UPDATE insurance_product SET product_name = #{productName}, "
            + "coverage_amount = #{coverageAmount}, premium_amount = #{premiumAmount}, "
            + "remark = #{remark} WHERE insurance_product_id = #{insuranceProductId}")
    int update(InsuranceProductRow row);

    @Update("UPDATE insurance_product SET enabled = #{enabled} WHERE insurance_product_id = #{id}")
    int setEnabled(@Param("id") long id, @Param("enabled") int enabled);
}
