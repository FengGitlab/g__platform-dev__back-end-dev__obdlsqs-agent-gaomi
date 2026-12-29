package lab.s2jh.orbita.lsqs.service;

import lab.s2jh.core.service.BaseService;
import lab.s2jh.orbita.lsqs.dao.BaseImageDao;
import lab.s2jh.orbita.lsqs.entity.BaseImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BaseImageService extends BaseService<BaseImage, Long> {

    @Autowired
    private BaseImageDao baseImageDao;

    @Autowired
    private GeoLayerService geoLayerService;

    @Override
    protected BaseImageDao getEntityDao() {
        return baseImageDao;
    }

    public List<BaseImage> findAllByCategoryId(Long categoryId) {
        return getEntityDao().findAllByBaseCategory_IdAndDisabledOrderBySortAsc(categoryId, false);
    }

    @Override
    public void delete(BaseImage entity) {
        Long layerId = entity.getGeoLayer().getId();

        entity.setGeoLayer(null);
        super.delete(save(entity));

        geoLayerService.deleteById(layerId);
    }

}
