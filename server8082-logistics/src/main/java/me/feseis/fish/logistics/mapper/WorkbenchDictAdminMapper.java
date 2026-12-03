package me.feseis.fish.logistics.mapper;

import java.util.List;
import java.util.Optional;

import me.feseis.fish.logistics.mapper.model.DictAdminRow;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 管理端字典读写。四张字典表结构一致，表名/列名由 service 白名单枚举传入，非用户输入。
 */
public interface WorkbenchDictAdminMapper {

    @Select("SELECT ${idColumn} AS id, ${nameColumn} AS name, enabled FROM ${tableName} "
            + "ORDER BY ${idColumn}")
    List<DictAdminRow> list(@Param("tableName") String tableName,
                            @Param("idColumn") String idColumn,
                            @Param("nameColumn") String nameColumn);

    @Select("SELECT ${idColumn} AS id, ${nameColumn} AS name, enabled FROM ${tableName} "
            + "WHERE ${idColumn} = #{id}")
    Optional<DictAdminRow> findById(@Param("tableName") String tableName,
                                    @Param("idColumn") String idColumn,
                                    @Param("nameColumn") String nameColumn,
                                    @Param("id") int id);

    @Select("SELECT ${idColumn} AS id, ${nameColumn} AS name, enabled FROM ${tableName} "
            + "WHERE ${nameColumn} = #{name} LIMIT 1")
    Optional<DictAdminRow> findByName(@Param("tableName") String tableName,
                                      @Param("idColumn") String idColumn,
                                      @Param("nameColumn") String nameColumn,
                                      @Param("name") String name);

    /** 字典主键非自增，取当前最大 id + 1；插入即启用。 */
    @Insert("INSERT INTO ${tableName} (${idColumn}, ${nameColumn}, enabled) "
            + "SELECT COALESCE(MAX(${idColumn}), 0) + 1, #{name}, 1 FROM ${tableName}")
    void insert(@Param("tableName") String tableName,
                @Param("idColumn") String idColumn,
                @Param("nameColumn") String nameColumn,
                @Param("name") String name);

    @Update("UPDATE ${tableName} SET ${nameColumn} = #{name} WHERE ${idColumn} = #{id}")
    int updateName(@Param("tableName") String tableName,
                   @Param("idColumn") String idColumn,
                   @Param("nameColumn") String nameColumn,
                   @Param("id") int id,
                   @Param("name") String name);

    @Update("UPDATE ${tableName} SET enabled = #{enabled} WHERE ${idColumn} = #{id}")
    int updateEnabled(@Param("tableName") String tableName,
                      @Param("idColumn") String idColumn,
                      @Param("id") int id,
                      @Param("enabled") int enabled);
}
