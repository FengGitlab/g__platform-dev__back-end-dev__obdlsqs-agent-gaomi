package lab.s2jh.orbita.lsqs.dao;


import lab.s2jh.core.dao.jpa.BaseDao;
import lab.s2jh.orbita.lsqs.entity.BaseImage;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BaseImageDao extends BaseDao<BaseImage, Long> {

    List<BaseImage> findAllByBaseCategory_IdAndDisabledOrderBySortAsc(Long categoryId, Boolean disabled);

}