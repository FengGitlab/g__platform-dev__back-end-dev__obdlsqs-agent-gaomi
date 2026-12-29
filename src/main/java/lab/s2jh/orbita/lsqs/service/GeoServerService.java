package lab.s2jh.orbita.lsqs.service;

import lab.s2jh.core.service.BaseService;
import lab.s2jh.orbita.lsqs.dao.GeoServerDao;
import lab.s2jh.orbita.lsqs.entity.GeoServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GeoServerService extends BaseService<GeoServer, Long>{
    
    @Autowired
    private GeoServerDao geoServerDao;

    @Override
    protected GeoServerDao getEntityDao() {
        return geoServerDao;
    }

    public List<GeoServer> findAll() {
        return getEntityDao().findAll();
    }

}
