package me.feseis.fish.logistics.mapper;

import java.util.List;
import java.util.Optional;

import me.feseis.fish.logistics.mapper.model.InsuranceRuleAdminRow;
import me.feseis.fish.logistics.mapper.model.PriceRuleAdminRow;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 管理端计费规则读写。运费规则按寄收关系只留一条启用，保价规则全局只留一条启用。
 */
public interface WorkbenchPricingAdminMapper {

    String PRICE_COLUMNS = "pr.price_rule_id, pr.freight_relation_id, fr.relation_name, "
            + "pr.first_weight, pr.first_price, pr.extra_unit, pr.extra_price, "
            + "pr.enabled, pr.created_at ";

    @Select("SELECT " + PRICE_COLUMNS
            + "FROM price_rule pr JOIN freight_relation fr "
            + "ON fr.freight_relation_id = pr.freight_relation_id "
            + "ORDER BY pr.freight_relation_id, pr.price_rule_id DESC")
    List<PriceRuleAdminRow> listPriceRules();

    @Select("SELECT " + PRICE_COLUMNS
            + "FROM price_rule pr JOIN freight_relation fr "
            + "ON fr.freight_relation_id = pr.freight_relation_id "
            + "WHERE pr.price_rule_id = #{priceRuleId}")
    Optional<PriceRuleAdminRow> findPriceRule(@Param("priceRuleId") long priceRuleId);

    @Update("UPDATE price_rule SET enabled = 0 WHERE freight_relation_id = #{relationId} AND enabled = 1")
    int disablePriceRulesByRelation(@Param("relationId") int relationId);

    @Insert("INSERT INTO price_rule "
            + "(freight_relation_id, first_weight, first_price, extra_unit, extra_price, enabled) "
            + "VALUES (#{freightRelationId}, #{firstWeight}, #{firstPrice}, #{extraUnit}, #{extraPrice}, 1)")
    @Options(useGeneratedKeys = true, keyProperty = "priceRuleId", keyColumn = "price_rule_id")
    void insertPriceRule(PriceRuleAdminRow row);

    @Update("UPDATE price_rule SET enabled = 1 WHERE price_rule_id = #{priceRuleId}")
    int enablePriceRule(@Param("priceRuleId") long priceRuleId);

    @Update("UPDATE price_rule SET enabled = 0 WHERE price_rule_id = #{priceRuleId}")
    int disablePriceRule(@Param("priceRuleId") long priceRuleId);

    @Select("SELECT insurance_rule_id, rate, min_fee, max_declared_value, enabled, created_at "
            + "FROM insurance_rule ORDER BY insurance_rule_id DESC")
    List<InsuranceRuleAdminRow> listInsuranceRules();

    @Select("SELECT insurance_rule_id, rate, min_fee, max_declared_value, enabled, created_at "
            + "FROM insurance_rule WHERE insurance_rule_id = #{insuranceRuleId}")
    Optional<InsuranceRuleAdminRow> findInsuranceRule(@Param("insuranceRuleId") long insuranceRuleId);

    @Update("UPDATE insurance_rule SET enabled = 0 WHERE enabled = 1")
    int disableAllInsuranceRules();

    @Insert("INSERT INTO insurance_rule (rate, min_fee, max_declared_value, enabled) "
            + "VALUES (#{rate}, #{minFee}, #{maxDeclaredValue}, 1)")
    @Options(useGeneratedKeys = true, keyProperty = "insuranceRuleId", keyColumn = "insurance_rule_id")
    void insertInsuranceRule(InsuranceRuleAdminRow row);

    @Update("UPDATE insurance_rule SET enabled = 1 WHERE insurance_rule_id = #{insuranceRuleId}")
    int enableInsuranceRule(@Param("insuranceRuleId") long insuranceRuleId);

    @Update("UPDATE insurance_rule SET enabled = 0 WHERE insurance_rule_id = #{insuranceRuleId}")
    int disableInsuranceRule(@Param("insuranceRuleId") long insuranceRuleId);
}
