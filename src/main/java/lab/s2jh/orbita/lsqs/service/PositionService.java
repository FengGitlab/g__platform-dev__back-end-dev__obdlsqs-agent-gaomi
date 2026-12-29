package lab.s2jh.orbita.lsqs.service;

import lab.s2jh.core.service.BaseService;
import lab.s2jh.orbita.lsqs.dao.PositionDao;
import lab.s2jh.orbita.lsqs.entity.Position;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PositionService extends BaseService<Position, Long> {

    @Autowired
    private PositionDao positionDao;

    @Override
    protected PositionDao getEntityDao() {
        return positionDao;
    }

    public List<Position> findAll() {
        return getEntityDao().findAll();
    }

    public List<Position> findAllEnabled() {
        return getEntityDao().findAllByDisabled(false);
    }

    public Position findEnabledOne(Long id) {
        return getEntityDao().findFirstByIdAndDisabled(id, false);
    }

}
