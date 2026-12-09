package org.wpy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.wpy.entity.Address;

import java.util.List;

@Mapper
public interface AddressMapper extends BaseMapper<Address> {

    /** 我的地址列表：默认地址置顶，其余按更新时间倒序 */
    @Select("SELECT * FROM address WHERE is_deleted = 0 AND user_id = #{userId} ORDER BY is_default DESC, update_time DESC")
    List<Address> selectByUserId(@Param("userId") Long userId);

    /** 取消该用户所有默认标记（设置/切换默认地址前调用） */
    @Update("UPDATE address SET is_default = 0, update_time = NOW() WHERE user_id = #{userId} AND is_deleted = 0")
    int clearDefault(@Param("userId") Long userId);

    /** 该用户地址总数 */
    @Select("SELECT COUNT(*) FROM address WHERE is_deleted = 0 AND user_id = #{userId}")
    Long countByUserId(@Param("userId") Long userId);

    /** 该用户最近更新的一条地址（删除默认地址后自动顶上） */
    @Select("SELECT * FROM address WHERE is_deleted = 0 AND user_id = #{userId} ORDER BY update_time DESC LIMIT 1")
    Address selectLatest(@Param("userId") Long userId);
}
