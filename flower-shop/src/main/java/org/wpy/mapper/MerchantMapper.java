package org.wpy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.wpy.entity.Merchant;
import org.wpy.vo.MerchantAdminVO;

@Mapper
public interface MerchantMapper extends BaseMapper<Merchant> {

    /** 按用户 id 查店铺（登录时取 merchantId） */
    @Select("SELECT * FROM merchant WHERE user_id = #{userId} AND is_deleted = 0 LIMIT 1")
    Merchant selectByUserId(@Param("userId") Long userId);

    /** 管理员：商家列表（联表带出登录账号、手机号） */
    @Select("""
            <script>
            SELECT m.id, m.user_id, m.shop_name, m.shop_logo, m.status, m.create_time,
                   u.username, u.phone
            FROM merchant m
            LEFT JOIN `user` u ON u.id = m.user_id
            WHERE m.is_deleted = 0
              <if test="keyword != null and keyword != ''">
                AND (m.shop_name LIKE CONCAT('%', #{keyword}, '%') OR u.username LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="status != null"> AND m.status = #{status} </if>
            ORDER BY m.create_time DESC
            </script>
            """)
    IPage<MerchantAdminVO> selectPageForAdmin(IPage<MerchantAdminVO> page,
                                              @Param("keyword") String keyword,
                                              @Param("status") Integer status);
}
