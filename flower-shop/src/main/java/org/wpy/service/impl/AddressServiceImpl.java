package org.wpy.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.wpy.dto.AddressDTO;
import org.wpy.entity.Address;
import org.wpy.exception.BusinessException;
import org.wpy.mapper.AddressMapper;
import org.wpy.service.AddressService;
import org.wpy.util.SecurityUtils;

import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    /** 单用户地址上限，防止被当作免费数据存储 */
    private static final int MAX_ADDRESS = 20;

    private final AddressMapper addressMapper;

    @Override
    public List<Address> listMine() {
        return addressMapper.selectByUserId(SecurityUtils.currentUserId());
    }

    @Override
    public Address detailMine(Long id) {
        return requireMine(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Address create(AddressDTO dto) {
        Long userId = SecurityUtils.currentUserId();
        Long count = addressMapper.countByUserId(userId);
        if (count != null && count >= MAX_ADDRESS) {
            throw BusinessException.badRequest("收货地址最多保存 " + MAX_ADDRESS + " 条，请先删除不用的地址");
        }
        // 首条地址自动设为默认
        boolean makeDefault = count == null || count == 0
                || (dto.getIsDefault() != null && dto.getIsDefault() == 1);
        if (makeDefault) {
            addressMapper.clearDefault(userId);
        }

        Address address = new Address();
        applyDto(address, dto);
        address.setUserId(userId);
        address.setIsDefault(makeDefault ? 1 : 0);
        addressMapper.insert(address);
        log.info("顾客 {} 新增收货地址：{}", userId, address.getReceiverName());
        return address;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Address update(AddressDTO dto) {
        if (dto.getId() == null) {
            throw BusinessException.badRequest("地址 id 不能为空");
        }
        Address address = requireMine(dto.getId());
        applyDto(address, dto);
        if (dto.getIsDefault() != null) {
            if (dto.getIsDefault() == 1) {
                addressMapper.clearDefault(address.getUserId());
                address.setIsDefault(1);
            } else {
                address.setIsDefault(0);
            }
        }
        addressMapper.updateById(address);
        return address;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Address address = requireMine(id);
        boolean wasDefault = address.getIsDefault() != null && address.getIsDefault() == 1;
        addressMapper.deleteById(id);
        if (wasDefault) {
            // 删掉默认地址后，把最近更新的一条顶上，避免结算页没有默认地址
            Address latest = addressMapper.selectLatest(address.getUserId());
            if (latest != null) {
                latest.setIsDefault(1);
                addressMapper.updateById(latest);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long id) {
        Address address = requireMine(id);
        addressMapper.clearDefault(address.getUserId());
        address.setIsDefault(1);
        addressMapper.updateById(address);
    }

    // ================= 内部方法 =================

    private Address requireMine(Long id) {
        Address address = addressMapper.selectById(id);
        if (address == null) {
            throw BusinessException.badRequest("收货地址不存在");
        }
        if (!Objects.equals(address.getUserId(), SecurityUtils.currentUserId())) {
            throw BusinessException.forbidden("无权操作他人的收货地址");
        }
        return address;
    }

    private void applyDto(Address address, AddressDTO dto) {
        address.setReceiverName(dto.getReceiverName().trim());
        address.setReceiverPhone(dto.getReceiverPhone().trim());
        address.setProvince(trimToNull(dto.getProvince()));
        address.setCity(trimToNull(dto.getCity()));
        address.setDistrict(trimToNull(dto.getDistrict()));
        address.setDetailAddress(dto.getDetailAddress().trim());
    }

    private String trimToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
