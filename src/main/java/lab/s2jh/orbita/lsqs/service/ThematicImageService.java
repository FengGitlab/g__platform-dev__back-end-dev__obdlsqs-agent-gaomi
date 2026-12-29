package lab.s2jh.orbita.lsqs.service;

import lab.s2jh.core.service.BaseService;
import lab.s2jh.orbita.lsqs.dao.ThematicImageDao;
import lab.s2jh.orbita.lsqs.entity.ThematicImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ThematicImageService extends BaseService<ThematicImage, Long>{
    
    @Autowired
    private ThematicImageDao thematicImageDao;

    @Autowired
    private GeoLayerService geoLayerService;

    @Override
    protected ThematicImageDao getEntityDao() {
        return thematicImageDao;
    }

    public List<ThematicImage> findAllByCategoryId(Long categoryId) {
        return getEntityDao().findAllByThemeCategory_IdAndDisabledOrderBySortAsc(categoryId, false);
    }

    @Override
    public void delete(ThematicImage entity) {
        Long layerId = entity.getGeoLayer().getId();

        entity.setGeoLayer(null);
        super.delete(save(entity));

        geoLayerService.deleteById(layerId);
    }

    public List<ThematicImage> findAll() {
        return getEntityDao().findAll();
    }

}
