package lab.s2jh.orbita.lsqs.dao;


import lab.s2jh.core.dao.jpa.BaseDao;

import org.springframework.stereotype.Repository;

import lab.s2jh.orbita.lsqs.entity.GeoLayer;

@Repository
public interface GeoLayerDao extends BaseDao<GeoLayer, Long> {

    void deleteById(Long id);

}