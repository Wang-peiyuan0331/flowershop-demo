package org.wpy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.wpy.dto.ReviewDTO;
import org.wpy.entity.Review;
import org.wpy.vo.ReviewSummaryVO;
import org.wpy.vo.ReviewVO;

public interface ReviewService {

    /** 顾客提交评价（订单必须已完成，一条明细只能评一次） */
    ReviewVO create(ReviewDTO dto);

    /** 顾客删除自己的评价 */
    void deleteMine(Long id);

    /** 顾客：我的评价分页 */
    IPage<ReviewVO> pageMine(int page, int size);

    /** 前台：商品评价分页 */
    IPage<ReviewVO> pageBySpu(Long spuId, int page, int size);

    /** 商品评价汇总（数量 / 平均分 / 好评率 / 星级分布） */
    ReviewSummaryVO summary(Long spuId);

    /** 商家：本店评价分页 */
    IPage<ReviewVO> pageByMerchant(int page, int size, Integer replyStatus);

    /** 商家回复评价（只能回复本店商品的评价） */
    void reply(Long id, String reply);

    /** 管理员：全量评价分页 */
    IPage<ReviewVO> pageForAdmin(int page, int size, String keyword, Integer rating);

    /** 内部复用：单条评价转 VO */
    ReviewVO toVO(Review review);
}
