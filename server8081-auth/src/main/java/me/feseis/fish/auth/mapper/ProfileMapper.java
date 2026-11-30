package me.feseis.fish.auth.mapper;

import java.time.LocalDate;
import java.util.Optional;

import me.feseis.fish.auth.mapper.model.ProfileRow;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface ProfileMapper {

    @Select("SELECT a.auth_account_id AS account_id, a.phone, p.real_name, p.nickname, "
            + "p.avatar_url, p.gender, p.birthday, p.email "
            + "FROM auth_account a "
            + "LEFT JOIN auth_user_profile p ON p.auth_account_id = a.auth_account_id "
            + "WHERE a.auth_account_id = #{accountId}")
    Optional<ProfileRow> find(@Param("accountId") String accountId);

    /** 全量覆盖编辑字段；历史缺资料行时补建。 */
    @Insert("INSERT INTO auth_user_profile "
            + "(auth_user_profile_id, auth_account_id, real_name, nickname, gender, birthday, email) "
            + "VALUES (#{profileId}, #{accountId}, "
            + "#{realName,jdbcType=VARCHAR}, #{nickname,jdbcType=VARCHAR}, "
            + "#{gender,jdbcType=INTEGER}, #{birthday,jdbcType=DATE}, #{email,jdbcType=VARCHAR}) "
            + "ON DUPLICATE KEY UPDATE "
            + "real_name = VALUES(real_name), nickname = VALUES(nickname), "
            + "gender = VALUES(gender), birthday = VALUES(birthday), email = VALUES(email)")
    int upsert(@Param("profileId") String profileId,
               @Param("accountId") String accountId,
               @Param("realName") String realName,
               @Param("nickname") String nickname,
               @Param("gender") Integer gender,
               @Param("birthday") LocalDate birthday,
               @Param("email") String email);

    @Update("UPDATE auth_user_profile SET avatar_url = #{avatarUrl} "
            + "WHERE auth_account_id = #{accountId}")
    int updateAvatar(@Param("accountId") String accountId,
                     @Param("avatarUrl") String avatarUrl);
}
