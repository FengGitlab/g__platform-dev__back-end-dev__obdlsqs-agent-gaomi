package lab.s2jh.orbita.lsqs.dao;


import lab.s2jh.core.dao.jpa.BaseDao;
import lab.s2jh.orbita.lsqs.entity.ThematicImage;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ThematicImageDao extends BaseDao<ThematicImage, Long> {

    List<ThematicImage> findAllByThemeCategory_IdAndDisabledOrderBySortAsc(Long categoryId, Boolean disabled);

}