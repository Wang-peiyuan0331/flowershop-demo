package org.wpy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.wpy.dto.AfterSaleDTO;
import org.wpy.vo.AfterSaleVO;

public interface AfterSaleService {

    AfterSaleVO create(AfterSaleDTO dto);

    IPage<AfterSaleVO> pageMine(int page, int size);

    void cancelMine(Long id);

    IPage<AfterSaleVO> pageByMerchant(int page, int size, String status);

    void approve(Long id, String remark);

    void reject(Long id, String remark);

    void completeRefund(Long id, String remark);
}
