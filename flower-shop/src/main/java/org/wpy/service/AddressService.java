package org.wpy.service;

import org.wpy.dto.AddressDTO;
import org.wpy.entity.Address;

import java.util.List;

public interface AddressService {

    /** 我的地址列表（默认地址置顶） */
    List<Address> listMine();

    /** 我的某条地址 */
    Address detailMine(Long id);

    /** 新增地址（首条自动设为默认） */
    Address create(AddressDTO dto);

    /** 修改地址 */
    Address update(AddressDTO dto);

    /** 删除地址（删的是默认地址时自动把最新一条顶上） */
    void delete(Long id);

    /** 设为默认地址 */
    void setDefault(Long id);
}
