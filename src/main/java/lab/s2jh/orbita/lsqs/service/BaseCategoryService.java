package lab.s2jh.orbita.lsqs.service;

import lab.s2jh.core.service.BaseService;
import lab.s2jh.core.util.OptionTree;
import lab.s2jh.orbita.lsqs.dao.BaseCategoryDao;
import lab.s2jh.orbita.lsqs.entity.BaseCategory;
import lab.s2jh.orbita.lsqs.entity.Position;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class BaseCategoryService extends BaseService<BaseCategory, Long>{
    
    @Autowired
    private BaseCategoryDao baseCategoryDao;

    @Override
    protected BaseCategoryDao getEntityDao() {
        return baseCategoryDao;
    }

    public OptionTree getOptionTree() {
        List<BaseCategory> baseCategories = getEntityDao().findAllByParentIsNullOrderBySortAsc();
        OptionTree root = new OptionTree("root", null);
        buildOptionTree(baseCategories, root);
        return root;
    }

    public OptionTree getEnabledOptionTree(Position position) {
        List<BaseCategory> baseCategories = getEntityDao().findAllByParentIsNullAndPositionOrderBySortAsc(position);
        OptionTree root = new OptionTree("root", null);
        buildEnabledOptionTree(baseCategories, root);
        return root;
    }

    private void buildOptionTree(List<BaseCategory> baseCategories, OptionTree root) {
        for (BaseCategory baseCatagory : baseCategories) {
            Map<String, Object> props = new HashMap<>();
            OptionTree newRoot = root.child(baseCatagory.getLabel(), baseCatagory.getId(), props);
            if (CollectionUtils.isNotEmpty(baseCatagory.getChildren())) {
                buildOptionTree(baseCatagory.getChildren(), newRoot);
            }
        }
    }

    private void buildEnabledOptionTree(List<BaseCategory> baseCategories, OptionTree root) {
        for (BaseCategory baseCatagory : baseCategories) {
            if (baseCatagory.getDisabled()) {
                continue;
            }
            Map<String, Object> props = new HashMap<>();
            OptionTree newRoot = root.child(baseCatagory.getLabel(), baseCatagory.getId(), props);
            if (CollectionUtils.isNotEmpty(baseCatagory.getChildren())) {
                buildEnabledOptionTree(baseCatagory.getChildren(), newRoot);
            }
        }
    }

}
